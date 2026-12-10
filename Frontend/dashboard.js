import { signOut } from './api.js';
import { button, message, node, shell } from './ui.js';
import { renderAddProject, renderCapacity, renderProjects } from './projects.js';
import { renderEmployees } from './employees.js';
import { renderMyProfile } from './MyProfile.js';

export function renderDashboard(user, onSignedOut, focus = false) {
  const manager = user.role === 'manager';
  const { sidebar, main } = shell('Dashboard', manager ? 'Manager account' : 'Employee account', focus);
  sidebar.classList.add('dashboard-sidebar');
main.classList.add('dashboard-main');
 const showProjectsFor = (currentUser) => {
  renderProjects(
    currentUser,
    () => renderDashboard(currentUser, onSignedOut, true),
    (updatedUser) => renderDashboard(updatedUser, onSignedOut, true),
    buildProjectsNav,
  );
};

const openProjects = () => showProjectsFor(user);
  const openAddProject = () => {
  renderAddProject(
    user,
    (updatedUser) => renderDashboard(updatedUser, onSignedOut, true),
    () => showProjectsFor(user),
  );
};
  const nav = node('nav');
  nav.setAttribute('aria-label', 'Workspace');
 const current = button('Dashboard', () => {
  renderDashboard(user, onSignedOut, true);
});
  current.setAttribute('aria-current', 'page');
  const coming = title => () => message(title, 'This page is outside the current starter.');
  const signOutButton = button('Sign out', () => message('Sign out', 'Are you sure you want to sign out?', async () => {
    await signOut();
    onSignedOut();
  }), 'sign-out');
  const openEmployees = (startOnAdd = false, employeePageUser = user) => {
  renderEmployees(employeePageUser, {
    dashboard: (currentUser) => renderDashboard(currentUser, onSignedOut, true),
    projects: showProjectsFor,
    profile: () => renderMyProfile(employeePageUser, nav),
    signOut: () => signOutButton.click(),
    availability: (currentUser) => {
      renderCapacity(currentUser, () => renderDashboard(currentUser, onSignedOut, true));
    },
  }, startOnAdd);
};
 nav.append(current, button('Projects', openProjects));

if (manager) {
  nav.append(button('Employees', () => openEmployees()));
}

nav.append(button('My Profile', () => renderMyProfile(user, nav)), signOutButton);
 function buildProjectsNav(currentUser, onBack) {
  const projectsNav = node('nav');
  projectsNav.setAttribute('aria-label', 'Workspace');

  const projectsButton = button('Projects', () => showProjectsFor(currentUser));
  projectsButton.setAttribute('aria-current', 'page');

  projectsNav.append(button('Dashboard', onBack), projectsButton);

  if (currentUser.role === 'manager') {
    projectsNav.append(
      button('Employees', () => openEmployees(false, currentUser)),
    );
  }

  projectsNav.append(
    button('My Profile', () => renderMyProfile(currentUser, projectsNav)),
    button('Sign out', () => signOutButton.click(), 'sign-out'),
  );

  return projectsNav;
}
  sidebar.append(nav);
  main.append(node('p', 'Welcome, ' + user.name.split(' ')[0]));
  const cards = node('div', undefined, 'cards');
  const metrics = manager
    ? [['Projects', user.projects.length], ['Employees', user.employeeCount]]
    : [['Assigned projects', user.projects.length], ['Position', user.position], ['Profile', user.profileStatus]];
  for (const [name, value] of metrics) {
    const card = node('div', undefined, 'card');
    card.append(node('p', name), node('strong', value));
    cards.append(card);
  }
  main.append(cards);
  const actions = node('div', undefined, 'actions');
 if (manager) actions.append(
  button('+ Add project', openAddProject),
  button('+ Add employee', () => openEmployees(true)),
  button('View availability', () => {
    renderCapacity(user, () => renderDashboard(user, onSignedOut, true));
  }),
);
  else actions.append(button('My projects', openProjects), button('My Profile', () => panelTitle.focus()));
  main.append(actions);

  const section = node('section');
  const projectTitle = node('h2', manager ? 'Projects overview' : 'My assigned projects');
  projectTitle.tabIndex = -1;
  section.append(projectTitle);
  if (!user.projects.length) section.append(node('p', 'No projects to show.'));
  else {
    const wrap = node('div', undefined, 'table-wrap');
    const table = node('table');
    table.setAttribute('aria-label', projectTitle.textContent);
    const head = table.createTHead().insertRow();
    const columns = manager
  ? ['Project', 'Assigned employees', 'Action']
  : ['Project', 'Description', 'My allocation', 'Action'];

for (const name of columns) {
      const th = node('th', name);
      th.scope = 'col';
      head.append(th);
    }
    const rows = table.createTBody();
    for (const project of user.projects) {
      const row = rows.insertRow();
      row.append(node('td', project.name), node('td', manager ? project.assignedEmployees : project.description));
      if (!manager) {
  const allocation = project.allocationPercent;
  row.append(node('td', allocation == null ? '—' : `${allocation}%`));
}
      const view = button(manager ? 'View project' : 'View details', () => message(project.name, project.description));
      view.setAttribute('aria-label', 'View ' + project.name);
      row.insertCell().append(view);
    }
    wrap.append(table);
    section.append(wrap);
  }
  main.append(section);

   const panelTitle = node('h2', 'My profile');
  panelTitle.tabIndex = -1;

  if (!manager) {
    const panel = node('section', undefined, 'panel');
    const profileActions = node('div', undefined, 'actions');

    profileActions.append(
      button('Edit my profile', coming('Edit my profile')),
    );

    panel.append(
      panelTitle,
      node('p', user.name + ' • ' + user.position),
      node('p', user.email),
      profileActions,
    );
    main.append(panel);
  }
}
