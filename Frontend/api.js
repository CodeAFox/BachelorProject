// Set DEMO_MODE to false only after implementing the session API in README.md.
const DEMO_MODE = true;
const storageKey = 'workspace-demo-role';
const demoPassword = 'workspace-demo';
const projects = [
  { name: 'Website redesign', description: 'Customer website refresh', assignedEmployees: 'Alex, Jamie' },
  { name: 'Internal portal', description: 'Employee tools', assignedEmployees: 'Alex, Jamie, Sam' },
  { name: 'Mobile app', description: 'Mobile application', assignedEmployees: 'Sam' }
];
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
export async function getSession() {
  if (!DEMO_MODE) return request('GET');
  const role = sessionStorage.getItem(storageKey);
  return Object.values(demos).find(user => user.role === role) ?? null;
}
export async function signIn(email, password) {
  if (!DEMO_MODE) return request('POST', { email, password });
  const user = Object.values(demos).find(user => user.email === email.toLowerCase());
  if (!user || password !== demoPassword) throw new Error('Email or password is incorrect.');
  sessionStorage.setItem(storageKey, user.role);
  return user;
}
export async function signOut() {
  if (!DEMO_MODE) return request('DELETE');
  sessionStorage.removeItem(storageKey);
}
