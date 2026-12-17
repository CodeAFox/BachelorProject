// Login now uses the backend JWT API.
const DEMO_MODE = false;
const storageKey = 'workspace-demo-role';
const demoPassword = 'workspace-demo';
const employeeSessionKey = 'workspace-demo-employee-email';
const createdEmployeeAccounts = new Map();
const passwordOverrides = new Map();
const passwordResetRequests = new Map();
const defaultEmployees = [
  {
    name: 'Alex Morgan',
    email: 'alex@example.com',
    position: 'Developer',
  },
  {
    name: 'Jamie Lee',
    email: 'jamie@example.com',
    position: 'Designer',
  },
  {
    name: 'Sam Taylor',
    email: 'sam@example.com',
    position: 'Developer',
  },
];

const deletedEmployeesKey = 'workspace-deleted-employees';

const deletedEmployeeEmails = new Set(
  JSON.parse(sessionStorage.getItem(deletedEmployeesKey) ?? '[]')
);
const projects = [
  { name: 'Website redesign', description: 'Customer website refresh', assignedEmployees: 'Alex, Jamie' },
  { name: 'Internal portal', description: 'Employee tools', assignedEmployees: 'Alex, Jamie, Sam' },
  { name: 'Mobile app', description: 'Mobile application', assignedEmployees: 'Sam' }

];
const projectsStorageKey = 'workspace-demo-projects';

let demoProjects = JSON.parse(
  sessionStorage.getItem(projectsStorageKey) ?? 'null'
) ?? projects;

export function saveDemoProjects(updatedProjects) {
  if (DEMO_MODE) {
    demoProjects = updatedProjects;

    sessionStorage.setItem(
      projectsStorageKey,
      JSON.stringify(updatedProjects)
    );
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
  const employees = getDemoEmployees();

  return {
    ...demos.manager,
    projects: demoProjects,
    employees,
    employeeCount: employees.length,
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

  if (deletedEmployeeEmails.has(demos.employee.email)) {
  return null;
}

return demoEmployee(demos.employee);
}

export async function signIn(email, password) {
  if (!DEMO_MODE) return request('POST', { email, password });

  const normalizedEmail = email.trim().toLowerCase();
  if (deletedEmployeeEmails.has(normalizedEmail)) {
  throw new Error('Email or password is incorrect.');
}
  const account = createdEmployeeAccounts.get(normalizedEmail);
  const user = account?.user ?? Object.values(demos).find(
    (demo) => demo.email === normalizedEmail,
  );

  const expectedPassword =
  passwordOverrides.get(normalizedEmail) ??
  account?.password ??
  demoPassword;

if (!user || password !== expectedPassword) {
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
export function getDemoEmployees() {
  return [
    ...defaultEmployees.filter(
      employee => !deletedEmployeeEmails.has(employee.email)
    ),
    ...getCreatedDemoEmployees(),
  ];
}

export function deleteDemoEmployeeAccount(email) {
  if (!DEMO_MODE || sessionStorage.getItem(storageKey) !== 'manager') {
    throw new Error('Only managers can delete employees.');
  }

  const normalizedEmail = email.trim().toLowerCase();

  const employee = getDemoEmployees().find(
    person => person.email === normalizedEmail
  );

  if (!employee) {
    throw new Error('Employee not found.');
  }

  const defaultEmployee = defaultEmployees.find(
    person => person.email === normalizedEmail
  );

  const legacyName = defaultEmployee?.name.split(' ')[0];

  const matchesEmployee = name =>
    name === employee.name || (legacyName && name === legacyName);

  const updatedProjects = demoProjects.map(project => {
    const assignedEmployees = (project.assignedEmployees ?? '')
      .split(',')
      .map(name => name.trim())
      .filter(name => name && !matchesEmployee(name));

    return {
      ...project,
      assignedEmployees: assignedEmployees.join(', ') || 'Unassigned',
      ...(project.allocations && {
        allocations: project.allocations.filter(
          allocation => !matchesEmployee(allocation.employee)
        ),
      }),
    };
  });

  if (defaultEmployee) {
    deletedEmployeeEmails.add(normalizedEmail);

    sessionStorage.setItem(
      deletedEmployeesKey,
      JSON.stringify([...deletedEmployeeEmails])
    );
  }

  createdEmployeeAccounts.delete(normalizedEmail);
  passwordOverrides.delete(normalizedEmail);
passwordResetRequests.delete(normalizedEmail);

  localStorage.removeItem(
    `profile-selections:${normalizedEmail}`
  );

  saveDemoProjects(updatedProjects);

  return demoManager();
}
export function requestPasswordReset(email) {
  if (!DEMO_MODE) {
    throw new Error('Password recovery API is not connected.');
  }

  const normalizedEmail = email.trim().toLowerCase();

  const account =
    createdEmployeeAccounts.get(normalizedEmail)?.user ??
    Object.values(demos).find(
      user => user.email === normalizedEmail
    );

  if (!account || deletedEmployeeEmails.has(normalizedEmail)) {
    throw new Error('No active demo account found.');
  }

  const code = crypto.getRandomValues(new Uint32Array(1))[0];

  const verificationCode = String(code % 1000000).padStart(6, '0');

  passwordResetRequests.set(normalizedEmail, {
    code: verificationCode,
    expiresAt: Date.now() + 10 * 60 * 1000,
    attempts: 0,
  });

  return verificationCode;
}

export function resetPassword(email, code, newPassword) {
  if (!DEMO_MODE) {
    throw new Error('Password recovery API is not connected.');
  }

  const normalizedEmail = email.trim().toLowerCase();
  const request = passwordResetRequests.get(normalizedEmail);

  if (deletedEmployeeEmails.has(normalizedEmail) ||
      !request || Date.now() >= request.expiresAt ||
      request.attempts >= 5) {
    throw new Error('Request a new verification code.');
  }

  if (request.code !== code.trim()) {
    request.attempts++;
    throw new Error('Incorrect verification code.');
  }

  if (checkInitialPassword(newPassword).some(check => !check.passed)) {
    throw new Error('Password too weak.');
  }

  passwordOverrides.set(normalizedEmail, newPassword);
  passwordResetRequests.delete(normalizedEmail);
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
async function backendRequest(path, method = 'GET', body) {
  const token = sessionStorage.getItem(tokenKey);

  if (!token) {
    throw new Error('Please sign in again.');
  }

  return sendBackendRequest(path, method, body, token);
}

async function sendBackendRequest(path, method, body, token) {
  const response = await fetch(`${API_URL}${path}`, {
    method,
    cache: 'no-store',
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

  if (response.status === 409 &&
      (path === '/allocations' || path.includes('/employees/'))) {
    throw new Error(
      'This assignment would exceed 100% allocation during the selected dates. ' +
      'Reduce the percentage or choose different dates.'
    );
  }

  if (!response.ok) {
    throw new Error(
      `Could not complete the request (HTTP ${response.status}).`
    );
  }

  const text = await response.text();
  return text.trim() ? JSON.parse(text) : null;
}

export async function fetchBackendEmployees(
  token = sessionStorage.getItem(tokenKey)
) {
  const employees = await sendBackendRequest(
    '/employees', 'GET', undefined, token
  );

  if (!Array.isArray(employees)) {
    throw new Error('The backend returned an unexpected employee list.');
  }

  return employees.map(entry => ({
    ...entry.employee,
    skills: entry.skills ?? [],
    training: entry.training ?? [],
  }));
}

export async function fetchBackendAllocations(
  employeeId,
  token = sessionStorage.getItem(tokenKey)
) {
  const allocations = await sendBackendRequest(
    `/projects/employees/${employeeId}`,
    'GET',
    undefined,
    token
  );

  if (!Array.isArray(allocations)) {
    throw new Error('The backend returned an unexpected allocation list.');
  }

  return allocations;
}

export async function createBackendProject(project) {
  return backendRequest('/projects', 'POST', {
    projectName: project.name,
    description: project.description,
  });
}

export async function updateBackendProject(id, project) {
  return backendRequest(`/projects/${id}`, 'PUT', {
    projectName: project.name,
    description: project.description,
  });
}

export async function deleteBackendProject(id) {
  return backendRequest(`/projects/${id}`, 'DELETE');
}

export async function createBackendEmployee(employee, password) {
  return backendRequest('/auth/addNewEmployee', 'POST', {
    employee: {
      name: employee.name,
      position: employee.position,
      role: 'EMPLOYEE',
    },
    email: employee.email,
    password,
  });
}

export async function createBackendAllocation(allocation) {
  return backendRequest('/allocations', 'POST', {
    employeeId: allocation.employeeId,
    projectId: allocation.projectId,
    allocationId: 0,
    startDate: allocation.startDate,
    endDate: allocation.endDate,
    allocationPercentage: allocation.allocationPercentage,
  });
}

export async function updateBackendAllocation(allocation) {
  return backendRequest(
    `/projects/${allocation.projectId}/employees/${allocation.employeeId}`,
    'PUT',
    allocation
  );
}

export async function deleteBackendAllocation(projectId, employeeId) {
  return backendRequest(
    `/projects/${projectId}/employees/${employeeId}`,
    'DELETE'
  );
}