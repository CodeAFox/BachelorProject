import { button, node, shell } from './ui.js';
import {checkInitialPassword, createBackendEmployee, getCreatedDemoEmployees } from './api.js';
import { renderProfileSelections } from './MyProfile.js';
import { fetchBackendEmployees, deleteBackendEmployee } from './api.js';

const demoEmployees = [
  { name: 'Alex Morgan', email: 'alex@example.com', position: 'Developer' },
  { name: 'Jamie Lee', email: 'jamie@example.com', position: 'Designer' },
  { name: 'Sam Taylor', email: 'sam@example.com', position: 'Developer' },
];

export function getEmployees(user) {
  return user.employees ?? [...demoEmployees, ...getCreatedDemoEmployees()];
}

export function renderEmployees(user, navigation, startOnAdd = false) {
  if (user.role !== 'manager') return;

  let currentUser = user;

  function openPage(title) {
      const { sidebar, main } = shell(title, 'Manager account', true);
      sidebar.classList.add('dashboard-sidebar');
      main.classList.add('dashboard-main', 'employees-page');
    const nav = node('nav');
    nav.setAttribute('aria-label', 'Workspace');

    const employees = button('Employees', showDirectory);
    employees.setAttribute('aria-current', 'page');

    nav.append(
      button('Dashboard', () => navigation.dashboard(currentUser)),
      button('Projects', () => navigation.projects(currentUser)),
      employees,
      button('My Profile', navigation.profile),
      button('Sign out', navigation.signOut, 'sign-out'),
    );

    sidebar.append(nav);
    main.append(node('p', 'Manager • Employees', 'account'));
    return main;
  }

  function showDirectory() {
    const main = openPage('Employees');
    const employees = getEmployees(currentUser);

    const actions = node('div', undefined, 'actions');
    actions.append(
      button('+ Add employee', showAddEmployee, 'employee-add-button'),
      button('View availability', () => navigation.availability(currentUser)),
    );

    const search = node('input');
    search.type = 'search';
    search.placeholder = 'Search by name';
    const searchLabel = node('label', 'Search employees');
    searchLabel.append(search);

    const position = node('select', undefined, 'employee-position-filter');
    position.setAttribute('aria-label', 'Position');
    const allPositions = node('option', 'Position: All');
    allPositions.value = '';
    position.append(allPositions);

    const positions = [...new Set([
  'Software Engineer',
  'Developer',
  'Designer',
  'QA Engineer',
  'Project Manager',
  'Business Analyst',
  ...employees.map(employee => employee.position).filter(Boolean),
])];
    for (const name of positions.sort()) {
      const option = node('option', name);
      option.value = name;
      position.append(option);
    }

    const filters = node('div', undefined, 'actions');
    filters.append(
      position,
      button('Apply filters', showResults),
      button('Clear filters', () => {
        search.value = '';
        position.value = '';
        showResults();
      }),
    );

    const wrapper = node('div', undefined, 'table-wrap');
    const table = node('table');
    table.setAttribute('aria-label', 'Employees');
    const header = table.createTHead().insertRow();

    for (const title of ['Name', 'Position', 'Action']) {
      const heading = node('th', title);
      heading.scope = 'col';
      header.append(heading);
    }

    const body = table.createTBody();
    wrapper.append(table);
    main.append(actions, searchLabel, filters, wrapper);

    function showResults() {
      const query = search.value.trim().toLowerCase();
      const matches = employees.filter((employee) =>
        employee.name.toLowerCase().includes(query) &&
        (!position.value || employee.position === position.value),
      );

      body.replaceChildren();

      for (const employee of matches) {
        const row = body.insertRow();
        const view = button('View profile', () => showProfile(employee));
        view.setAttribute('aria-label', `View profile for ${employee.name}`);
        row.append(node('td', employee.name), node('td', employee.position));
        const actionCell = row.insertCell();
actionCell.append(view);

// Keep manager accounts out of this employee-delete flow.
if (employee.role === 'EMPLOYEE') {
  const remove = button('Delete', async () => {
    if (remove.disabled) return;

    if (!window.confirm(`Delete "${employee.name}"?`)) return;

    remove.disabled = true;

    try {
      await deleteBackendEmployee(employee.id);
    } catch (problem) {
      window.alert(problem.message);
      remove.disabled = false;
      return;
    }

    try {
      const updatedEmployees = await fetchBackendEmployees();

      currentUser = {
        ...currentUser,
        employees: updatedEmployees,
        employeeCount: updatedEmployees.length,
      };

      showDirectory();
    } catch (problem) {
      window.alert(
        `Employee deleted, but refreshing failed. ${problem.message} ` +
        'Reload the page.'
      );
    }
  });

  remove.setAttribute('aria-label', `Delete ${employee.name}`);
  actionCell.append(remove);
}
      }

      if (matches.length === 0) {
        const cell = body.insertRow().insertCell();
        cell.colSpan = 3;
        cell.textContent = 'No employees match your filters.';
      }
    }

    showResults();
  }

  function showProfile(employee) {
    const main = openPage('Employee profile');
    const projects = currentUser.projects.filter((project) => {
      if (project.allocations) {
        return project.allocations.some(
          ({ employee: name }) => name === employee.name,
        );
      }

      const names = (project.assignedEmployees ?? '')
        .split(',')
        .map((name) => name.trim());

      // The original demo projects store employees by first name.
      const firstName = employee.name.split(' ')[0];
      const uniqueFirstName = getEmployees(currentUser).filter(
        ({ name }) => name.split(' ')[0] === firstName,
      ).length === 1;

      return names.includes(employee.name) ||
        (uniqueFirstName && names.includes(firstName));
    });

   const detailsCard = node('section', undefined, 'employee-profile-card');
detailsCard.setAttribute('aria-label', 'Employee details');

const details = node('div', undefined, 'employee-profile-details');

for (const [label, value] of [
  ['Full name', employee.name],
  ['Email', employee.email],
  ['Position', employee.position],
]) {
  const field = node('p');
  field.append(node('strong', `${label}:`), ` ${value}`);
  details.append(field);
}

detailsCard.append(details);

const projectsCard = node('section', undefined, 'employee-profile-card');
projectsCard.append(node('h2', 'Assigned projects'));

if (projects.length) {
  const list = node('ul', undefined, 'employee-profile-projects');
  for (const project of projects) {
    const allocation = project.allocations?.find(
  (entry) => entry.employee === employee.name,
);
const percentage = allocation?.percent;

const item = node('li');
item.append(
  node('span', project.name),
  node(
    'span',
    percentage == null ? 'Not set' : `${percentage}%`,
    'employee-project-allocation',
  ),
);
list.append(item);
  }
  projectsCard.append(list);
} else {
  projectsCard.append(node('p', 'No assigned projects.'));
}

main.append(
  detailsCard,
  projectsCard,
  renderProfileSelections(employee, { editable: false }),
);

    const actions = node('div', undefined, 'actions');
    actions.append(button('Back to Employees', showDirectory));
    main.append(actions);
  }

  function showAddEmployee() {
    const main = openPage('Add employee');
    main.classList.add('dashboard-main', 'employee-form-page');
    main.previousElementSibling.classList.add('dashboard-sidebar');

const form = node('form', undefined, 'employee-form');

    function appendField(label, type) {
      const wrapper = node('label', label);
      const input = node('input');
      input.type = type;
      input.required = true;
      wrapper.append(input);
      form.append(wrapper);
      return input;
    }

    const name = appendField('Full name', 'text');
      const email = appendField('Email', 'email');
      const passwordLabel = node('label', 'Initial password');
passwordLabel.htmlFor = 'initial-password';

const password = node('input');
password.id = 'initial-password';
password.type = 'password';
password.autocomplete = 'new-password';
password.setAttribute('aria-describedby', 'initial-password-error');

const passwordError = node('p', '', 'error');
passwordError.id = 'initial-password-error';
passwordError.setAttribute('role', 'alert');
passwordError.hidden = true;

const togglePassword = button('', () => {
  const reveal = password.type === 'password';
  password.type = reveal ? 'text' : 'password';
  togglePassword.setAttribute('aria-label', reveal ? 'Hide password' : 'Show password');
  togglePassword.classList.toggle('is-revealed', reveal);
}, 'password-toggle');

togglePassword.setAttribute('aria-label', 'Show password');
togglePassword.setAttribute('aria-controls', password.id);
togglePassword.innerHTML = `
  <svg width="20" height="20" viewBox="0 0 24 24"
       fill="none" stroke="currentColor" stroke-width="1.7"
       stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
    <path d="M2 12s3.5-6 10-6 10 6 10 6-3.5 6-10 6-10-6-10-6Z"/>
    <circle cx="12" cy="12" r="2.5"/>
    <path class="password-eye-slash" d="M3 3l18 18"/>
  </svg>
`;

const passwordInputWrap = node('div', undefined, 'password-input-wrap');
passwordInputWrap.append(password, togglePassword);

const passwordField = node('div', undefined, 'employee-password-field');
passwordField.append(passwordLabel, passwordInputWrap, passwordError);
form.append(passwordField);
   const positionLabel = node('label', 'Position');
const position = node('select', undefined, 'employee-position-filter');
position.required = true;

const placeholder = node('option', 'Select a position');
placeholder.value = '';
placeholder.disabled = true;
placeholder.selected = true;
position.append(placeholder);

const positions = [...new Set([
  'Software Engineer',
  'Developer',
  'Designer',
  'QA Engineer',
  'Project Manager',
  'Business Analyst',
  ...getEmployees(currentUser)
    .map((employee) => employee.position)
    .filter(Boolean),
])].sort();

for (const name of positions) {
  const option = node('option', name);
  option.value = name;
  position.append(option);
}

positionLabel.append(position);
form.append(positionLabel);

    const error = node('p', '', 'error');
    error.setAttribute('role', 'alert');
    error.hidden = true;

    const save = button('Save employee');
    save.type = 'submit';

    const actions = node('div', undefined, 'actions');
    actions.append(save, button('Cancel', showDirectory));
    form.append(error, actions);
    main.append(form);

    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        if (save.disabled) return;
error.hidden = true;
        if (checkInitialPassword(password.value).some(({ passed }) => !passed)) {
  passwordError.textContent = 'Password too weak';
  passwordError.hidden = false;
  password.setAttribute('aria-invalid', 'true');
  password.focus();
  return;
}

passwordError.hidden = true;
password.removeAttribute('aria-invalid');

      const employee = {
        name: name.value.trim(),
        email: email.value.trim().toLowerCase(),
        position: position.value.trim(),
      };

      const employees = getEmployees(currentUser);

      if (!employee.name || !employee.position) {
        error.textContent = 'Enter a full name and position.';
        error.hidden = false;
        return;
      }

      if (employees.some((existing) =>
        (existing.email ?? '').toLowerCase() === employee.email ||
        existing.name.toLowerCase() === employee.name.toLowerCase(),
      )) {
        error.textContent = 'An employee with that name or email already exists.';
        error.hidden = false;
        return;
        }
        save.disabled = true;

try {
  await createBackendEmployee(employee, password.value);
} catch (failure) {
  error.textContent = failure.message;
  error.hidden = false;
  save.disabled = false;
  return;
}

password.value = '';

try {
  const updatedEmployees = await fetchBackendEmployees();

  currentUser = {
    ...currentUser,
    employees: updatedEmployees,
    employeeCount: updatedEmployees.length,
  };

  showDirectory();
} catch (failure) {
  error.textContent =
    `Employee created, but refreshing failed. ${failure.message} ` +
    'Reload the page; do not create the account again.';
  error.hidden = false;
}
      showDirectory();
    });
  }

  async function loadEmployees() {
  const main = openPage('Employees');
  main.append(node('p', 'Loading employees…'));

  try {
    const employees = await fetchBackendEmployees();

    currentUser = {
      ...currentUser,
      employees,
      employeeCount: employees.length,
    };

    if (startOnAdd) showAddEmployee();
    else showDirectory();
  } catch (problem) {
    main.replaceChildren(
      node('p', problem.message, 'error'),
      button('Try again', loadEmployees),
    );
  }
}

loadEmployees();
}