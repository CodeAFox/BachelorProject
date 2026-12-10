import { node, shell } from './ui.js';

export function renderMyProfile(user, nav) {
  const account = user.role === 'manager' ? 'Manager' : 'Employee';
  const { sidebar, main } = shell('My Profile', `${account} account`, true);
  sidebar.classList.add('dashboard-sidebar');
  main.classList.add('dashboard-main', 'my-profile-page');
  for (const item of nav.querySelectorAll('button')) {
    if (item.textContent === 'My Profile') {
      item.setAttribute('aria-current', 'page');
    } else {
      item.removeAttribute('aria-current');
    }
  }

  sidebar.append(nav);
   const card = node('section', undefined, 'my-profile-card');
  card.append(node('h2', user.name));

  const details = node('dl', undefined, 'my-profile-details');
  const position = user.position ?? (account === 'Manager' ? 'Manager' : 'Not set');

  for (const [label, value] of [
    ['Email', user.email],
    ['Position', position],
  ]) {
    const detail = node('div');
    detail.append(node('dt', label), node('dd', value));
    details.append(detail);
  }

  card.append(details);
  main.append(card);
}