import { node, shell } from './ui.js';

export function renderMyProfile(user, nav) {
  const account = user.role === 'manager' ? 'Manager' : 'Employee';
  const { sidebar, main } = shell('My Profile', `${account} account`, true);

  for (const item of nav.querySelectorAll('button')) {
    if (item.textContent === 'My Profile') {
      item.setAttribute('aria-current', 'page');
    } else {
      item.removeAttribute('aria-current');
    }
  }

  sidebar.append(nav);
  main.append(node('p', `${account} • My Profile`, 'account'));

  for (const [label, value] of [
    ['Full name', user.name],
    ['Email', user.email],
    ['Position', user.position ?? 'Manager'],
  ]) {
    const field = node('input');
    field.type = 'text';
    field.value = value;
    field.readOnly = true;

    const fieldLabel = node('label', label);
    fieldLabel.append(field);
    main.append(fieldLabel);
  }
}