// Set DEMO_MODE to false only after implementing the session API in README.md.
const DEMO_MODE = true;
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

async function request(method, body) {
  const response = await fetch('/api/session', {
    method, credentials: 'same-origin', cache: 'no-store',
    ...(body && { headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) })
  });
  if (response.status === 401 && method === 'GET') return null;
  if (response.status === 401 && method === 'POST') throw new Error('Email or password is incorrect.');
  if (!response.ok) throw new Error('Workspace is unavailable. Please try again.');
  return response.status === 204 ? null : response.json();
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