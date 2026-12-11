const app = document.querySelector('#app');
const dialog = document.querySelector('#dialog');

export function node(tag, value, className) {
  const result = document.createElement(tag);
  if (value !== undefined) result.textContent = value;
  if (className) result.className = className;
  return result;
}

export function button(label, action, className) {
  const control = node('button', label, className);
  control.type = 'button';
  if (action) control.addEventListener('click', action);
  return control;
}

export function message(title, body, confirm) {
  dialog.querySelector('h2').textContent = title;
  dialog.querySelector('p').textContent = body;
  dialog.querySelector('form').replaceChildren(button(confirm ? 'Cancel' : 'Close', () => dialog.close()));
  if (confirm) {
    const submit = button('Sign out now', async () => {
      submit.disabled = true;
      try { await confirm(); dialog.close(); }
      catch (error) { dialog.querySelector('p').textContent = error.message; }
      finally { submit.disabled = false; }
    });
    dialog.querySelector('form').append(submit);
  }
  dialog.showModal();
}

export function shell(title, account, focus = false) {
  const sidebar = node('aside');
  sidebar.append(node('p', 'Workspace', 'brand'));

if (account) {
  sidebar.append(node('p', account, 'account'));
}
  const main = node('main');
  const h1 = node('h1', title);
  h1.tabIndex = -1;
  main.append(h1);
  app.replaceChildren(sidebar, main);
  app.removeAttribute('aria-busy');
  document.title = title + ' | Workspace';
  if (focus) h1.focus();
  return { sidebar, main };
}
