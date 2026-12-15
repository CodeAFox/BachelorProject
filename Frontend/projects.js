import { button, message, node, shell } from "./ui.js";
import { getEmployees } from './employees.js';
import {
  createBackendProject,
  updateBackendProject,
  deleteBackendProject,
  getSession,
  createBackendAllocation,
updateBackendAllocation,
  fetchBackendAllocations,
deleteBackendAllocation
} from './api.js';


export function renderProjects(user, onBack, onUpdate, buildNav) {
  const isManager = user.role === "manager";
  const account = isManager ? "Manager account" : "Employee account";
  const { sidebar, main } = shell("Projects", account, true);
  sidebar.classList.add('dashboard-sidebar');
main.classList.add('dashboard-main', 'project-form-page');

  sidebar.classList.add('dashboard-sidebar');
main.classList.add('dashboard-main');

if (buildNav) {
  sidebar.append(buildNav(user, onBack));
} else {
  const nav = node('nav');
  nav.setAttribute('aria-label', 'Workspace');
  nav.append(button('Back to Dashboard', onBack));
  sidebar.append(nav);
}

  if (isManager && onUpdate) {
  const actions = node('div', undefined, 'actions');

  actions.append(button('+ Add project', () => {
    renderAddProject(
      user,
      (updatedUser) => renderProjects(
        updatedUser,
        () => onUpdate(updatedUser),
        onUpdate,
      ),
      () => renderProjects(user, onBack, onUpdate),
    );
  }));

  main.append(actions);
}

  const searchLabel = node("label", "Search projects");
  const search = node("input");
  search.type = "search";
  search.id = "project-search";
  search.placeholder = "Enter a project name";
  searchLabel.htmlFor = search.id;
  main.append(searchLabel, search);

  const results = node("section");
  results.setAttribute("aria-label", "Project results");
  main.append(results);

  function showProjects() {
    const query = search.value.trim().toLowerCase();
    const matchingProjects = user.projects.filter((project) =>
      project.name.toLowerCase().includes(query),
    );

    results.replaceChildren();

    if (matchingProjects.length === 0) {
      const text = query
        ? "No projects match your search."
        : "No projects to show.";
      results.append(node("p", text));
      return;
    }

    const wrapper = node("div", undefined, "table-wrap");
    const table = node("table");
    table.setAttribute("aria-label", "Projects");

    const header = table.createTHead().insertRow();
    const columns = isManager
  ? ['Project', 'Assigned employees', 'Action']
  : ['Project', 'Description', 'My allocation', 'Action'];

    for (const column of columns) {
      const heading = node("th", column);
      heading.scope = "col";
      header.append(heading);
    }

    const body = table.createTBody();

    for (const project of matchingProjects) {
      const row = body.insertRow();
      const summary = isManager
        ? project.assignedEmployees
        : project.description;

      row.append(node("td", project.name), node("td", summary || "—"));
      if (!isManager) {
  const allocation = project.allocationPercent;
  row.append(node('td', allocation == null ? '—' : `${allocation}%`));
}

 const details = button('View details', () => {
  const description =
    project.description || 'No description available.';

  const assignments = (project.allocations ?? []).map(allocation =>
    `${allocation.employee}: ${allocation.percent}% ` +
    `(${allocation.startDate || 'Not set'} to ` +
    `${allocation.endDate || 'Not set'})`
  );

  message(
    project.name,
    `${description} • Assigned employees: ` +
    (assignments.length
      ? assignments.join('; ')
      : 'No saved assignments.')
  );
});
      details.setAttribute("aria-label", `View details for ${project.name}`);
      const actionCell = row.insertCell();
actionCell.append(details);

if (isManager && onUpdate) {
  const projectIndex = user.projects.indexOf(project);

  const edit = button('Edit', () => {
    renderAddProject(
      user,
      (updatedUser) => {
        renderProjects(
          updatedUser,
          () => onUpdate(updatedUser),
          onUpdate,
        );
      },
      () => renderProjects(user, onBack, onUpdate),
      projectIndex,
    );
  });

  edit.setAttribute('aria-label', `Edit ${project.name}`);
  actionCell.append(edit);
  const remove = button('Delete', async () => {
  if (remove.disabled) return;

  if (!window.confirm(`Delete "${project.name}"?`)) return;

  remove.disabled = true;

  try {
    await deleteBackendProject(project.id);
  } catch (problem) {
    message('Could not delete project', problem.message);
    remove.disabled = false;
    return;
  }

  try {
    const updatedUser = await getSession();

    if (!updatedUser) {
      throw new Error('Please sign in again.');
    }

    renderProjects(
      updatedUser,
      () => onUpdate(updatedUser),
      onUpdate,
      buildNav,
    );
  } catch (problem) {
    message(
      'Project deleted',
      `Refreshing failed. ${problem.message} Reload the page.`,
    );
  }
});

remove.setAttribute('aria-label', `Delete ${project.name}`);
actionCell.append(remove);
}
    }

    wrapper.append(table);
    results.append(wrapper);
  }

  search.addEventListener("input", showProjects);
  showProjects();
}
export function renderAddProject(user, onSave, onCancel, projectIndex) {
  const existingProject = user.projects[projectIndex];
  const title = existingProject ? 'Edit project' : 'Add project';
  const { sidebar, main } = shell(title, 'Manager account', true);
  sidebar.classList.add('dashboard-sidebar');
main.classList.add('dashboard-main', 'project-form-page');

  const nav = node('nav');
  nav.setAttribute('aria-label', 'Workspace');
  nav.append(button('Back to Projects', onCancel));
  sidebar.append(nav);

  const form = node('form');

  const nameInput = node('input');
  nameInput.id = 'project-name';
  nameInput.type = 'text';
  nameInput.required = true;

  const nameLabel = node('label', 'Project name');
  nameLabel.htmlFor = nameInput.id;

  const descriptionInput = node('textarea');
  descriptionInput.id = 'project-description';
  descriptionInput.rows = 4;
  nameInput.value = existingProject?.name ?? '';
  descriptionInput.value = existingProject?.description ?? '';

  const descriptionLabel = node('label', 'Description (optional)');
  descriptionLabel.htmlFor = descriptionInput.id;
 


  const error = node('p', '', 'error');
  error.setAttribute('role', 'alert');
  error.hidden = true;

  const savedAssignments = existingProject?.assignedEmployees ?? '';
let assignedEmployees = savedAssignments === 'Unassigned'
  ? []
  : savedAssignments.split(',')
      .map((name) => name.trim())
      .filter(Boolean)
      .map(employeeFullName);

const draftPercentages = new Map(
  (existingProject?.allocations ?? []).map(
    ({ employee, percent }) => [employee, String(percent)],
  ),
  );
  const draftDates = new Map(
  (existingProject?.allocations ?? []).map(allocation => [
    allocation.employee,
    {
      startDate: allocation.startDate ?? '',
      endDate: allocation.endDate ?? '',
    },
  ])
);

const allocationFields = new Map();
const assignedLabel = node('h2', 'Assigned employees');
const assignedSummary = node('p');
const allocationSection = node('div');

function showAllocationFields() {
  assignedSummary.textContent =
    assignedEmployees.join(', ') || 'No employees selected';

  allocationSection.replaceChildren();
  allocationFields.clear();

  for (const employee of assignedEmployees) {
   
    const input = node('input');
    input.type = 'number';
    input.min = '0';
    input.max = '100';
    input.step = '1';
    input.required = true;
    input.value = draftPercentages.get(employee) ?? '0';

    input.addEventListener('input', () => {
      draftPercentages.set(employee, input.value);
    });

    const label = node(
  'label',
  `Allocation (%) for ${employee}`
);
    label.append(input);
    allocationSection.append(label);
    allocationFields.set(employee, input);
    const dates = draftDates.get(employee) ?? {
  startDate: '',
  endDate: '',
};
draftDates.set(employee, dates);

const startInput = node('input');
startInput.type = 'date';
startInput.required = true;
startInput.value = dates.startDate;

const endInput = node('input');
endInput.type = 'date';
endInput.required = true;
endInput.value = dates.endDate;
endInput.min = startInput.value;

startInput.addEventListener('input', () => {
  dates.startDate = startInput.value;
  endInput.min = startInput.value;
});

endInput.addEventListener('input', () => {
  dates.endDate = endInput.value;
});

const startLabel = node('label', `Start date for ${employee}`);
startLabel.append(startInput);

const endLabel = node('label', `End date for ${employee}`);
endLabel.append(endInput);

allocationSection.append(startLabel, endLabel);
  }
}

const chooseEmployees = button('Choose employees', () => {
  renderEmployeePicker(main, assignedEmployees, getEmployees(user), (selection) => {
    assignedEmployees = selection;
    showAllocationFields();
  });
});

showAllocationFields();

  const save = button(existingProject ? 'Save changes' : 'Save project');
  save.type = 'submit';

  const actions = node('div', undefined, 'actions');
  actions.append(save, button('Cancel', onCancel));
const assignmentPanel = node('section', undefined, 'project-assignment-panel');
assignmentPanel.append(
  assignedLabel,
  assignedSummary,
  chooseEmployees,
  allocationSection,
  node(
    'p',
    'If nobody is selected, the manager is assigned automatically.',
    'project-form-hint',
  ),
);

form.classList.add('project-form');
form.append(
  nameLabel,
  nameInput,
  descriptionLabel,
  descriptionInput,
  assignmentPanel,
  error,
  actions,
);
  main.append(form);
  assignmentPanel.hidden = false;
  let savedProjectId = existingProject?.id ?? null;
let creationAttempted = false;
  form.addEventListener('submit', async event => {
  event.preventDefault();

  if (save.disabled) return;

  error.hidden = true;

  const name = nameInput.value.trim();

  if (!name) {
    error.textContent = 'Enter a project name.';
    error.hidden = false;
    nameInput.focus();
    return;
  }

  for (const employeeName of assignedEmployees) {
  const dates = draftDates.get(employeeName);
  const percent = Number(draftPercentages.get(employeeName));

  if (
    !dates?.startDate ||
    !dates?.endDate ||
    dates.endDate < dates.startDate ||
    !Number.isInteger(percent) ||
    percent < 1 ||
    percent > 100
  ) {
    error.textContent =
      `For ${employeeName}, enter valid dates and a percentage from 1 to 100.`;
    error.hidden = false;
    return;
  }
}

  save.disabled = true;

  try {
   const projectData = {
  name,
  description: descriptionInput.value.trim()
};

if (savedProjectId !== null) {
  await updateBackendProject(savedProjectId, projectData);
} else {
  creationAttempted = true;

  const createdProject = await createBackendProject(projectData);

  if (!Number.isInteger(createdProject.id)) {
    throw new Error(
      'Project creation returned no valid ID. Reload before trying again.'
    );
  }

  savedProjectId = createdProject.id;
}

if (existingProject) {
  const removedEmployeeIds = [...new Set(
  (existingProject.allocations ?? [])
    .filter(allocation =>
      !assignedEmployees.includes(allocation.employee)
    )
    .map(allocation => allocation.employeeId)
)];

for (const employeeId of removedEmployeeIds) {
  await deleteBackendAllocation(
    existingProject.id,
    employeeId
  );
}
} // End existing-project removal logic

for (const employeeName of assignedEmployees) {
  const matches = getEmployees(user).filter(
    employee => employee.name === employeeName
  );

  if (matches.length !== 1) {
    throw new Error(
      `Could not uniquely identify ${employeeName}.`
    );
  }

  const employee = matches[0];
  const dates = draftDates.get(employeeName);

  const savedAllocations =
    await fetchBackendAllocations(employee.id);

  const previous = savedAllocations.find(
    allocation => allocation.projectId === savedProjectId  );

  const allocation = {
    employeeId: employee.id,
    projectId: savedProjectId,
    startDate: dates.startDate,
    endDate: dates.endDate,
    allocationPercentage: Number(
      draftPercentages.get(employeeName)
    ),
  };

  if (previous) {
    await updateBackendAllocation({
      ...allocation,
      allocationId: previous.allocationId,
    });
  } else {
    await createBackendAllocation(allocation);
  }
}
  } catch (problem) {
    const creationUncertain =
  creationAttempted && savedProjectId === null;

error.textContent = creationUncertain
  ? `${problem.message} Creation could not be confirmed. ` +
    'Reload and check the project list before creating it again.'
  : savedProjectId !== null
    ? `Project saved, but some changes may be incomplete. ` +
      `${problem.message} You can retry Save.`
    : problem.message;

error.hidden = false;
save.disabled = creationUncertain;
return;
  }

  // Creation succeeded. Keep saving disabled to prevent duplicates.
  try {
    const updatedUser = await getSession();

    if (!updatedUser) {
      throw new Error('Please sign in again.');
    }

    onSave(updatedUser);
  } catch (problem) {
    error.textContent =
      `Project saved, but refreshing failed. ${problem.message} ` +
      'Reload the page; do not create it again.';
    error.hidden = false;
  }
});
}

const demoEmployees = [
  { name: 'Alex Morgan', position: 'Developer' },
  { name: 'Jamie Lee', position: 'Designer' },
  { name: 'Sam Taylor', position: 'Developer' },
];

function renderEmployeePicker(main, assignedEmployees, roster, onConfirm) {
  const projectForm = [...main.childNodes];
  const selection = new Set(assignedEmployees);
  const employees = [...roster];

for (const name of assignedEmployees) {
  const fullName = demoEmployees.find(
    (employee) => employee.name.split(' ')[0] === name,
  )?.name;

  if (fullName) {
    selection.delete(name);
    selection.add(fullName);
  } else if (!employees.some((employee) => employee.name === name)) {
    employees.push({ name, position: '—' });
  }
}
  const title = node('h1', 'Choose employees');
  title.tabIndex = -1;

  const search = node('input');
  search.type = 'search';
  search.id = 'employee-picker-search';

  const searchLabel = node('label', 'Search employees');
  searchLabel.htmlFor = search.id;

  const table = node('table');
  table.setAttribute('aria-label', 'Employees to assign');

  const header = table.createTHead().insertRow();
  for (const column of ['Select', 'Employee', 'Position']) {
    const heading = node('th', column);
    heading.scope = 'col';
    header.append(heading);
  }

  const body = table.createTBody();
  const wrapper = node('div', undefined, 'table-wrap');
  wrapper.append(table);

  function showEmployees() {
  const query = search.value.trim().toLowerCase();
  const matches = employees.filter(({ name }) =>
    name.toLowerCase().includes(query),
  );

    body.replaceChildren();

    for (const { name, position } of matches) {
      const row = body.insertRow();
      const checkbox = node('input');
      checkbox.type = 'checkbox';
      checkbox.checked = selection.has(name);
      checkbox.setAttribute('aria-label', `Select ${name}`);

      checkbox.addEventListener('change', () => {
        if (checkbox.checked) selection.add(name);
        else selection.delete(name);
      });

      row.insertCell().append(checkbox);
      row.append(node('td', name), node('td', position));
    }

    if (matches.length === 0) {
      const cell = body.insertRow().insertCell();
      cell.colSpan = 3;
      cell.textContent = 'No employees match your search.';
    }
  }

  function returnToForm() {
    main.replaceChildren(...projectForm);
    main.querySelector('h1')?.focus();
  }

  const actions = node('div', undefined, 'actions');
  actions.append(
    button('Confirm selection', () => {
      onConfirm([...selection]);
      returnToForm();
    }),
    button('Cancel', returnToForm),
  );

  search.addEventListener('input', showEmployees);
  main.replaceChildren(title, searchLabel, search, wrapper, actions);
  showEmployees();
  title.focus();
}
function allocatedPercent(projects, employee, excludedProject) {
  return projects.reduce((total, project) => {
    if (project === excludedProject) return total;

    return total + (project.allocations ?? [])
      .filter((allocation) => allocation.employee === employee)
      .reduce((sum, allocation) => sum + allocation.percent, 0);
  }, 0);
}

function employeeFullName(name) {
  return demoEmployees.find(
    (employee) => employee.name.split(' ')[0] === name,
  )?.name ?? name;
}
export function renderCapacity(user, onBack) {
  const { sidebar, main } = shell(
    'Employee availability',
    'Manager account',
    true,
  );
  sidebar.classList.add('dashboard-sidebar');
main.classList.add('dashboard-main', 'capacity-page');

  const nav = node('nav');
  nav.setAttribute('aria-label', 'Workspace');
  nav.append(button('Back to Dashboard', onBack));
  sidebar.append(nav);

  const table = node('table');
  table.setAttribute('aria-label', 'Employee capacity');

  const header = table.createTHead().insertRow();
  for (const title of ['Employee', 'Projects today', 'Allocated', 'Remaining']) {
    const heading = node('th', title);
    heading.scope = 'col';
    header.append(heading);
  }

  const employees = new Set(getEmployees(user).map(({ name }) => name));
  for (const project of user.projects) {
    for (const { employee } of project.allocations ?? []) {
      employees.add(employee);
    }
  }

 const body = table.createTBody();

function showToday() {
  body.replaceChildren();

  for (const employee of employees) {
 const now = new Date();
const today =
  `${now.getFullYear()}-` +
  `${String(now.getMonth() + 1).padStart(2, '0')}-` +
  `${String(now.getDate()).padStart(2, '0')}`;

const allocated = user.projects.reduce((total, project) => {
  return total + (project.allocations ?? [])
    .filter(allocation =>
      allocation.employee === employee &&
      allocation.startDate &&
      allocation.endDate &&
      allocation.startDate <= today &&
      allocation.endDate >= today
    )
    .reduce((sum, allocation) => sum + allocation.percent, 0);
}, 0);
  const remaining = 100 - allocated;

  const projectsToday = user.projects.flatMap(project =>
  (project.allocations ?? [])
    .filter(allocation =>
      allocation.employee === employee &&
      allocation.startDate &&
      allocation.endDate &&
      allocation.startDate <= today &&
      allocation.endDate >= today
    )
    .map(allocation =>
      `${project.name}: ${allocation.percent}%`
    )
);
  const remainingCell = node('td', `${remaining}%`, 'capacity-remaining');

  const meter = node('meter', undefined, 'capacity-meter');
  meter.min = 0;
  meter.max = 100;
  meter.value = remaining;
  meter.setAttribute('aria-label', `Remaining capacity for ${employee}`);

  remainingCell.append(meter);
body.insertRow().append(
  node('td', employee),
  node(
    'td',
    projectsToday.length
      ? projectsToday.join('; ')
      : 'No assignments today'
  ),
  node('td', `${allocated}%`),
  remainingCell,
);

  }
}
  const wrapper = node('div', undefined, 'table-wrap');
  wrapper.append(table);
  main.append(wrapper);
  showToday();

let displayedDay = new Date().toDateString();

const dayCheck = window.setInterval(() => {
  // Stop checking after leaving this page.
  if (!main.isConnected) {
    window.clearInterval(dayCheck);
    return;
  }

  const currentDay = new Date().toDateString();

  if (currentDay !== displayedDay) {
    displayedDay = currentDay;
    showToday();
  }
}, 1000);
}