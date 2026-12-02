import { getSession } from './api.js';
import { renderDashboard } from './dashboard.js';
import { renderLogin } from './login.js';

function showLogin(notice = '', focus = false) {
  renderLogin(user => showDashboard(user, true), notice, focus);
}

function showDashboard(user, focus = false) {
  renderDashboard(user, () => showLogin('You have been signed out.', true), focus);
}

try {
  const user = await getSession();
  if (user) showDashboard(user);
  else showLogin();
} catch {
  showLogin('Could not restore your session. Please sign in again.');
}
