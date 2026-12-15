import {
  signIn,
  requestPasswordReset,
  resetPassword,
} from './api.js';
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
  const forgotPassword = button(
  'Forgot password?',
  () => renderForgotPassword(onSignedIn),
  'forgot-password'
);

form.append(forgotPassword);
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
function renderForgotPassword(onSignedIn) {
  const { main } = shell(
    'Reset password',
    'Account recovery',
    true
  );

  const form = node('form');

  const email = node('input');
  email.type = 'email';
  email.required = true;
  email.placeholder = 'Enter your email';

  const label = node('label', 'Email');
  label.append(email);

  const error = node('p', '', 'error');
  error.setAttribute('role', 'alert');
  error.hidden = true;

  const submit = button('Send verification code');
  submit.type = 'submit';

  form.append(
    label,
    error,
    submit,
    button(
      'Back to sign in',
      () => renderLogin(onSignedIn),
      'forgot-password'
    )
  );

  main.append(
    node('p', 'Enter the email associated with your account.'),
    form
  );

  form.addEventListener('submit', event => {
    event.preventDefault();

    try {
      const code = requestPasswordReset(email.value);

      renderNewPassword(
        email.value,
        code,
        onSignedIn
      );
    } catch (failure) {
      error.textContent = failure.message;
      error.hidden = false;
    }
  });
}

function renderNewPassword(email, demoCode, onSignedIn) {
  const { main } = shell(
    'Create a new password',
    'Account recovery',
    true
  );

  const form = node('form');

  const code = node('input');
  code.required = true;
  code.inputMode = 'numeric';
  code.maxLength = 6;
  code.autocomplete = 'one-time-code';

  const codeLabel = node('label', 'Verification code');
  codeLabel.append(code);

  const password = node('input');
  password.type = 'password';
  password.required = true;
  password.autocomplete = 'new-password';

  const passwordLabel = node('label', 'New password');
  passwordLabel.append(password);

  const confirmPassword = node('input');
  confirmPassword.type = 'password';
  confirmPassword.required = true;
  confirmPassword.autocomplete = 'new-password';

  const confirmLabel = node('label', 'Confirm password');
  confirmLabel.append(confirmPassword);

  const error = node('p', '', 'error');
  error.setAttribute('role', 'alert');
  error.hidden = true;

  const submit = button('Reset password');
  submit.type = 'submit';

  form.append(
    codeLabel,
    passwordLabel,
    confirmLabel,
    error,
    submit,
    button(
      'Back to sign in',
      () => renderLogin(onSignedIn),
      'forgot-password'
    )
  );

  main.append(
    node(
      'p',
      `Demo verification code: ${demoCode}`,
      'notice'
    ),
    form
  );

  form.addEventListener('submit', event => {
    event.preventDefault();
    error.hidden = true;

    if (password.value !== confirmPassword.value) {
      error.textContent = 'Passwords do not match.';
      error.hidden = false;
      return;
    }

    try {
      resetPassword(email, code.value, password.value);

      renderLogin(
        onSignedIn,
        'Password successfully reset. You can now sign in.',
        true
      );
    } catch (failure) {
      error.textContent = failure.message;
      error.hidden = false;
    }
  });
}