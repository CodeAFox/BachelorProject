import { signOut } from './api.js';
import { button, message, node, shell } from './ui.js';
import { renderAddProject, renderProjects } from './projects.js';

export function renderDashboard(user, onSignedOut, focus = false) {
  const manager = user.role === 'manager';
  const { sidebar, main } = shell('Dashboard', manager ? 'Manager account' : 'Employee account', focus);
  const openProjects = () => {
  renderProjects(
    user,
    () => renderDashboard(user, onSignedOut, true),
    (updatedUser) => renderDashboard(updatedUser, onSignedOut, true),
  );
};
  const openAddProject = () => {
  renderAddProject(
    user,
    updatedUser => renderDashboard(updatedUser, onSignedOut, true),
    () => renderDashboard(user, onSignedOut, true)
  );
};
  const nav = node('nav');
  nav.setAttribute('aria-label', 'Workspace');
  const current = button('Dashboard', () => main.querySelector('h1').focus());
  current.setAttribute('aria-current', 'page');
  const coming = title => () => message(title, 'This page is outside the current starter.');
  const signOutButton = button('Sign out', () => message('Sign out', 'Are you sure you want to sign out?', async () => {
    await signOut();
    onSignedOut();
  }), 'sign-out');
  nav.append(current, button('Projects', openProjects), button('Employees', coming('Employees')), button('My Profile', coming('My Profile')), signOutButton);
  sidebar.append(nav);
  main.append(node('p', 'Welcome, ' + user.name.split(' ')[0]));
  const cards = node('div', undefined, 'cards');
  const metrics = manager
    ? [['Projects', user.projects.length], ['Employees', user.employeeCount], ['Available today', user.available.length]]
    : [['Assigned projects', user.projects.length], ['Position', user.position], ['Profile', user.profileStatus]];
  for (const [name, value] of metrics) {
    const card = node('div', undefined, 'card');
    card.append(node('p', name), node('strong', value));
    cards.append(card);
  }
  main.append(cards);
  const availability = 'Available: ' + (user.available?.join(', ') || 'None') + '\nUnavailable: ' + (user.unavailable?.join(', ') || 'None');
  const actions = node('div', undefined, 'actions');
  if (manager) actions.append(button('+ Add project', openAddProject), button('+ Add employee', coming('Add employee')), button('View availability', () => message('Today’s availability', availability)));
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
    for (const name of ['Project', manager ? 'Assigned employees' : 'Description', 'Action']) {
      const th = node('th', name);
      th.scope = 'col';
      head.append(th);
    }
    const rows = table.createTBody();
    for (const project of user.projects) {
      const row = rows.insertRow();
      row.append(node('td', project.name), node('td', manager ? project.assignedEmployees : project.description));
      const view = button(manager ? 'View project' : 'View details', () => message(project.name, project.description));
      view.setAttribute('aria-label', 'View ' + project.name);
      row.insertCell().append(view);
    }
    wrap.append(table);
    section.append(wrap);
  }
  main.append(section);

  const panel = node('section', undefined, 'panel');
  const panelTitle = node('h2', manager ? 'Today’s availability' : 'My profile');
  panelTitle.tabIndex = -1;
  panel.append(panelTitle);
  if (manager) for (const line of availability.split('\n')) panel.append(node('p', line));
  else {
    const profileActions = node('div', undefined, 'actions');
    profileActions.append(button('Edit my profile', coming('Edit my profile')));
    panel.append(node('p', user.name + ' • ' + user.position), node('p', user.email), profileActions);
  }
  main.append(panel);
}
