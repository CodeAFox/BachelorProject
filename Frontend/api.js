// Login now uses the backend JWT API.
const DEMO_MODE = false;
const storageKey = 'workspace-demo-role';
const demoPassword = 'workspace-demo';
const employeeSessionKey = 'workspace-demo-employee-email';
const createdEmployeeAccounts = new Map();
const projects = [
  { name: 'Website redesign', description: 'Customer website refresh', assignedEmployees: 'Alex, Jamie' },
  { name: 'Internal portal', description: 'Employee tools', assignedEmployees: 'Alex, Jamie, Sam' },
  { name: 'Mobile app', description: 'Mobile application', assignedEmployees: 'Sam' }

];
let demoProjects = projects;

export function saveDemoProjects(updatedProjects) {
  if (DEMO_MODE) {
    demoProjects = updatedProjects;
  }
}
const demos = {
  manager: { role: 'manager', name: 'Manager', email: 'manager@example.com', profileStatus: 'Up to date', employeeCount: 3, available: ['Alex Morgan', 'Sam Taylor'], unavailable: ['Jamie Lee'], projects },
  employee: { role: 'employee', name: 'Alex Morgan', email: 'alex@example.com', position: 'Developer', profileStatus: 'Up to date', projects: projects.slice(0, 2) }
};

const API_URL = 'http://localhost:8080';
const tokenKey = 'workspace-auth-token';

function readToken(token) {
  try {
    const payload = token.split('.')[1];
    const base64 = payload
      .replace(/-/g, '+')
      .replace(/_/g, '/');

    const padded = base64.padEnd(
      Math.ceil(base64.length / 4) * 4,
      '='
    );

    const bytes = Uint8Array.from(
      atob(padded),
      character => character.charCodeAt(0)
    );

    return JSON.parse(new TextDecoder().decode(bytes));
  } catch {
    throw new Error('The backend returned an invalid login token.');
  }
}

async function loadBackendUser(token) {
  const claims = readToken(token);
  const role = String(claims.role ?? '').toLowerCase();

  if (
    !claims.sub ||
    !Number.isFinite(claims.exp) ||
    claims.exp * 1000 <= Date.now() ||
    !['manager', 'employee'].includes(role)
  ) {
    sessionStorage.removeItem(tokenKey);
    return null;
  }

  // This authenticated request lets the backend validate the token.
  const response = await fetch(`${API_URL}/projects`, {
    headers: {
      Authorization: `Bearer ${token}`,
    },
    cache: 'no-store',
  });

  if (response.status === 401) {
    sessionStorage.removeItem(tokenKey);
    return null;
  }

  if (!response.ok) {
    throw new Error(
      `Could not load projects (HTTP ${response.status}).`
    );
    return response.json();
  }

  const backendProjects = await response.json();

  if (!Array.isArray(backendProjects)) {
    throw new Error('The backend returned an unexpected project list.');
  }
const employees = await fetchBackendEmployees(token);

const currentEmployee = employees.find(employee =>
  employee.email?.trim().toLowerCase() ===
  claims.sub.trim().toLowerCase()
);

if (!currentEmployee) {
  throw new Error('Could not find your employee profile.');
}

const allocationEmployees = role === 'manager'
  ? employees
  : [currentEmployee];
const allocationLists = await Promise.all(
  allocationEmployees.map(employee =>
    fetchBackendAllocations(employee.id, token)
  )
);

const allocations = allocationLists.flat();

const loadedProjects = backendProjects.map(project => {
  const projectAllocations = allocations
    .filter(allocation => allocation.projectId === project.id)
    .map(allocation => ({
      ...allocation,
      employee: employees.find(
        employee => employee.id === allocation.employeeId
      )?.name ?? `Employee ${allocation.employeeId}`,
      percent: allocation.allocationPercentage,
    }));

  return {
    id: project.id,
    name: project.projectName,
    description: project.description ?? '',
    allocations: projectAllocations,
    assignedEmployees: [...new Set(
      projectAllocations.map(allocation => allocation.employee)
    )].join(', '),
  };

});
    const employeeProjects = loadedProjects
  .filter(project => project.allocations.length > 0)
  .map(project => ({
    ...project,
    allocationPercent: project.allocations[0].percent,
  }));
  return {
    email: claims.sub,
    id: currentEmployee.id,
name: currentEmployee.name,
    position: currentEmployee.position,
skills: currentEmployee.skills ?? [],
training: currentEmployee.training ?? [],
    role,
    profileStatus: 'Not loaded',
    employees,
employeeCount: employees.length,
    available: [],
    unavailable: [],

   projects: role === 'manager'
  ? loadedProjects
  : employeeProjects,
  };
  
}

async function request(method, body) {
  if (method === 'DELETE') {
    // The backend uses stateless JWTs: sign out locally.
    sessionStorage.removeItem(tokenKey);
    sessionStorage.removeItem(storageKey);
    sessionStorage.removeItem(employeeSessionKey);
    return null;
  }

  if (method === 'GET') {
    const token = sessionStorage.getItem(tokenKey);
    return token ? loadBackendUser(token) : null;
  }

  const response = await fetch(`${API_URL}/auth/login`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({
      username: body.email.trim(),
      password: body.password,
    }),
  });

  if (response.status === 401 || response.status === 403) {
    throw new Error('Email or password is incorrect.');
  }

  if (!response.ok) {
    throw new Error(
      `Login failed (HTTP ${response.status}).`
    );
  }

  // The backend returns the token as plain text.
  const token = (await response.text()).trim();
  const user = await loadBackendUser(token);

  if (!user) {
    throw new Error('Your session is invalid. Please sign in again.');
  }

  sessionStorage.setItem(tokenKey, token);
  return user;
}
export function getCreatedDemoEmployees() {
  return [...createdEmployeeAccounts.values()].map(({ user }) => user);
}
export function checkInitialPassword(password) {
  const value = password.trim();
  const blockedExamples = [
    'password1234',
    'password123!',
    'qwerty123456',
    '123456789012',
    'workspace-demo',
  ];

  return [
    { label: 'At least 12 characters', passed: value.length >= 12 },
    {
      label: 'More than one distinct character',
      passed: new Set(value).size > 1,
    },
    {
      label: 'Avoids the demo password and common examples',
      passed: value.length > 0 && !blockedExamples.includes(value.toLowerCase()),
    },
  ];
}
export function createDemoEmployeeAccount(employee, password) {
  if (!DEMO_MODE || sessionStorage.getItem(storageKey) !== 'manager') {
    throw new Error('Sign in as the demo manager to create an employee account.');
  }

  const email = employee.email.trim().toLowerCase();
  const emailInUse = Object.values(demos).some((user) => user.email === email);

  if (emailInUse || createdEmployeeAccounts.has(email)) {
    throw new Error('An account with that email already exists.');
  }

  if (checkInitialPassword(password).some((check) => !check.passed)) {
  throw new Error('Choose a password that meets all the listed checks.');
  }
  createdEmployeeAccounts.set(email, {
    password,
    user: {
      name: employee.name,
      email,
      position: employee.position,
      role: 'employee',
      profileStatus: 'Up to date',
      projects: [],
    },
  });
}

function demoManager() {
  return {
    ...demos.manager,
    projects: demoProjects,
    employeeCount: demos.manager.employeeCount + createdEmployeeAccounts.size,
  };
}

function demoEmployee(user) {
  if (!user) return null;

  // The original demo projects list Alex by first name.
  const legacyName = user.email === 'alex@example.com' ? 'Alex' : null;
  const assignedProjects = [];

  for (const project of demoProjects) {
    const allocation = project.allocations?.find(
      ({ employee }) => employee === user.name,
    );

    if (allocation) {
      assignedProjects.push({
        ...project,
        allocationPercent: allocation.percent,
      });
    } else if (!project.allocations) {
      const names = (project.assignedEmployees ?? '')
        .split(',')
        .map((name) => name.trim());

      if (names.includes(user.name) || names.includes(legacyName)) {
        assignedProjects.push({ ...project, allocationPercent: null });
      }
    }
  }

  return { ...user, projects: assignedProjects };
}
export async function getSession() {
  if (!DEMO_MODE) return request('GET');

  const role = sessionStorage.getItem(storageKey);
  if (role === 'manager') return demoManager();
  if (role !== 'employee') return null;

  const employeeEmail = sessionStorage.getItem(employeeSessionKey);
  if (employeeEmail) {
    return demoEmployee(createdEmployeeAccounts.get(employeeEmail)?.user);
  }

  return demoEmployee(demos.employee);
}

export async function signIn(email, password) {
  if (!DEMO_MODE) return request('POST', { email, password });

  const normalizedEmail = email.trim().toLowerCase();
  const account = createdEmployeeAccounts.get(normalizedEmail);
  const user = account?.user ?? Object.values(demos).find(
    (demo) => demo.email === normalizedEmail,
  );

  if (!user || password !== (account?.password ?? demoPassword)) {
    throw new Error('Email or password is incorrect.');
  }

  sessionStorage.setItem(storageKey, user.role);

  if (account) {
    sessionStorage.setItem(employeeSessionKey, normalizedEmail);
  } else {
    sessionStorage.removeItem(employeeSessionKey);
  }

  return user.role === 'manager' ? demoManager() : demoEmployee(user);
}

export async function signOut() {
  if (!DEMO_MODE) return request('DELETE');

  sessionStorage.removeItem(storageKey);
  sessionStorage.removeItem(employeeSessionKey);
}
export async function createBackendProject(project) {
  const token = sessionStorage.getItem(tokenKey);

  if (!token) {
    throw new Error('Please sign in again.');
  }

  const response = await fetch(`${API_URL}/projects`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify({
      projectName: project.name,
      description: project.description,
    }),
  });

  if (!response.ok) {
    throw new Error(
      `Could not save project (HTTP ${response.status}).`
    );
  }
  return response.json();
  
}
export async function updateBackendProject(id, project) {
  const token = sessionStorage.getItem(tokenKey);

  if (!token) {
    throw new Error('Please sign in again.');
  }

  const response = await fetch(`${API_URL}/projects/${id}`, {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify({
      projectName: project.name,
      description: project.description,
    }),
  });

  if (!response.ok) {
    throw new Error(
      `Could not update project (HTTP ${response.status}).`
    );
  }

  return response.json();
}
export async function deleteBackendProject(id) {
  const token = sessionStorage.getItem(tokenKey);

  if (!token) {
    throw new Error('Please sign in again.');
  }

  const response = await fetch(`${API_URL}/projects/${id}`, {
    method: 'DELETE',
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  if (!response.ok) {
    throw new Error(
      `Could not delete project (HTTP ${response.status}).`
    );
  }
}
export async function fetchBackendEmployees(
  token = sessionStorage.getItem(tokenKey)
) {

  if (!token) {
    throw new Error('Please sign in again.');
  }

  const response = await fetch(`${API_URL}/employees`, {
    headers: {
      Authorization: `Bearer ${token}`,
    },
    cache: 'no-store',
  });

  if (!response.ok) {
    throw new Error(
      `Could not load employees (HTTP ${response.status}).`
    );
  }

  const employees = await response.json();

  if (!Array.isArray(employees)) {
    throw new Error('The backend returned an unexpected employee list.');
  }

  return employees.map(entry => ({
  ...entry.employee,
  skills: entry.skills ?? [],
  training: entry.training ?? [],
}));
}
export async function createBackendEmployee(employee, password) {
  const token = sessionStorage.getItem(tokenKey);

  if (!token) {
    throw new Error('Please sign in again.');
  }

  const response = await fetch(`${API_URL}/auth/addNewEmployee`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify({
      employee: {
        name: employee.name,
        position: employee.position,
        role: 'EMPLOYEE',
      },
      email: employee.email,
      password,
    }),
  });

  if (!response.ok) {
    throw new Error(
      `Could not create employee (HTTP ${response.status}).`
    );
  }
}
export async function deleteBackendEmployee(id) {
  const token = sessionStorage.getItem(tokenKey);

  if (!token) {
    throw new Error('Please sign in again.');
  }

  const response = await fetch(`${API_URL}/employees/${id}`, {
    method: 'DELETE',
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  if (!response.ok) {
    throw new Error(
      `Could not delete employee (HTTP ${response.status}).`
    );
  }
}
export async function fetchBackendAllocations(
  employeeId,
  token = sessionStorage.getItem(tokenKey)
) {
  if (!token) {
    throw new Error('Please sign in again.');
  }

  const response = await fetch(
    `${API_URL}/projects/employees/${employeeId}`,
    {
      headers: {
        Authorization: `Bearer ${token}`,
      },
      cache: 'no-store',
    }
  );

  if (!response.ok) {
    throw new Error(
      `Could not load allocations (HTTP ${response.status}).`
    );
  }

  const allocations = await response.json();

  if (!Array.isArray(allocations)) {
    throw new Error('The backend returned an unexpected allocation list.');
  }

  return allocations;
}
export async function createBackendAllocation(allocation) {
  const token = sessionStorage.getItem(tokenKey);

  if (!token) {
    throw new Error('Please sign in again.');
  }

  const response = await fetch(`${API_URL}/allocations`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify({
      employeeId: allocation.employeeId,
      projectId: allocation.projectId,
      startDate: allocation.startDate,
      endDate: allocation.endDate,
      allocationPercentage: allocation.allocationPercentage,
    }),
  });
if (response.status === 409) {
  throw new Error(
    'This assignment would exceed 100% allocation during the selected dates. ' +
    'Reduce the percentage or choose different dates.'
  );
}
  if (!response.ok) {
    throw new Error(
      `Could not save allocation (HTTP ${response.status}).`
    );
  }
}
export async function updateBackendAllocation(allocation) {
  const token = sessionStorage.getItem(tokenKey);

  if (!token) {
    throw new Error('Please sign in again.');
  }

  const response = await fetch(
    `${API_URL}/projects/${allocation.projectId}` +
    `/employees/${allocation.employeeId}`,
    {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token}`,
      },
      body: JSON.stringify(allocation),
    }
  );
if (response.status === 409) {
  throw new Error(
    'This assignment would exceed 100% allocation during the selected dates. ' +
    'Reduce the percentage or choose different dates.'
  );
}
  if (!response.ok) {
    throw new Error(
      `Could not update allocation (HTTP ${response.status}).`
    );
  }
}
export async function deleteBackendAllocation(projectId, employeeId) {
  const token = sessionStorage.getItem(tokenKey);

  if (!token) {
    throw new Error('Please sign in again.');
  }

  const response = await fetch(
    `${API_URL}/projects/${projectId}/employees/${employeeId}`,
    {
      method: 'DELETE',
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  if (!response.ok) {
    throw new Error(
      `Could not remove assignment (HTTP ${response.status}).`
    );
  }
}
export async function requestBackendProfile(path, method = 'GET', body) {
  const token = sessionStorage.getItem(tokenKey);

  const response = await fetch(`${API_URL}${path}`, {
    method,
    headers: {
      Authorization: `Bearer ${token}`,
      ...(body !== undefined && {
        'Content-Type': 'application/json',
      }),
    },
    ...(body !== undefined && {
      body: JSON.stringify(body),
    }),
  });

  if (!response.ok) {
    throw new Error(
      `Could not ${method === 'GET' ? 'load' : 'save'} profile changes ` +
      `(HTTP ${response.status}).`
    );
  }

  if (method === 'GET') {
    return response.json();
  }
}