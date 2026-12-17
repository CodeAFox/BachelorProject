import { signIn } from './api.js';
import { button, node, shell } from './ui.js';

export function renderLogin(onSignedIn, notice = '', focus = false) {
 const { sidebar, main } = shell('Sign in', '', focus);

sidebar.classList.add('login-sidebar');
main.classList.add('login-main');
  if (notice) {
    const status = node('p', notice, 'notice');
    status.setAttribute('role', 'status');
    main.append(status);
  }
  const form = node('form');
  const error = node('p', '', 'error');
  error.setAttribute('role', 'alert');
  error.hidden = true;
  for (const [name, type, autocomplete] of [['Email','email','username'], ['Password','password','current-password']]) {
    const label = node('label', name);
    const input = node('input');
    Object.assign(input, { name: type, type, placeholder: 'Enter ' + name.toLowerCase(), required: true, autocomplete });
    label.append(input);
    form.append(label);
  }
  const submit = button('Sign in');
  submit.type = 'submit';
  const actions = node('div', undefined, 'actions');
  actions.append(submit);
  form.append(error, actions);
 
  form.addEventListener('submit', async event => {
    event.preventDefault();
    submit.disabled = true;
    error.hidden = true;
    const data = new FormData(form);
    try { onSignedIn(await signIn(data.get('email').trim(), data.get('password'))); }
    catch (failure) {
      error.hidden = false;
      error.textContent = failure.message;
      form.elements.password.focus();
    }
    finally { submit.disabled = false; }
  });
  main.append(form);
}
