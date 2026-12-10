import { button, node, shell } from './ui.js';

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
    main.append(renderProfileSelections(user));
}
const skillOptions = [
  'JavaScript', 'TypeScript', 'Python', 'Java', 'C#',
  'C++', 'Ruby', 'SQL', 'HTML', 'CSS',
  'React', 'Node.js', 'Spring Boot', 'REST API development', 'Git',
  'Docker', 'Cypress', 'Playwright', 'Automated testing', 'CI/CD',
];

const trainingOptions = [
  'Agile and Scrum Fundamentals',
  'Accessibility Fundamentals',
  'Secure Coding Fundamentals',
  'Cloud Computing Fundamentals',
  'Test Automation Workshop',
  'Data Protection and GDPR',
];

export function renderProfileSelections(user, { editable = true } = {}) {
  const email = user.email?.trim().toLowerCase();
  const storageKey = `profile-selections:${email}`;
  let saved = (email && JSON.parse(localStorage.getItem(storageKey))) || {
    skills: [],
    trainings: [],
  };

  const section = node(
    'section',
    undefined,
    editable ? 'my-profile-card' : 'employee-profile-card',
  );
 function showProfileSelections() {
  const header = node('div', undefined, 'profile-selections-header');
header.append(node('h2', 'Skills and training'));

if (editable) {
  header.append(
    button('Edit profile', editProfileSelections, 'profile-edit-button'),
  );
}

  const skills = node('section', undefined, 'profile-skills-panel');
  skills.append(
    node('h3', 'Skills'),
    selectionList(saved.skills, 'No skills selected.'),
  );

  const training = node('section', undefined, 'profile-training-panel');
  training.append(
    node('h3', 'Completed training'),
    selectionList(saved.trainings, 'No training selected.'),
  );

  const panels = node('div', undefined, 'profile-selections-grid');
  panels.append(skills, training);

  section.replaceChildren(header, panels);
}
  function editProfileSelections() {
    const skills = createSelectionEditor('Skills', skillOptions, saved.skills);
    const trainings = createSelectionEditor(
      'Completed training',
      trainingOptions,
      saved.trainings,
    );

    const actions = node('div', undefined, 'actions');
    actions.append(
      button('Save changes', () => {
        saved = {
          skills: skills.getValues(),
          trainings: trainings.getValues(),
        };
        localStorage.setItem(storageKey, JSON.stringify(saved));
        showProfileSelections();
      }),
      button('Cancel', showProfileSelections),
    );

    section.replaceChildren(
      node('h2', 'Edit profile'),
      skills.element,
      trainings.element,
      actions,
    );
    skills.focus();
  }

  showProfileSelections();
  return section;
}

function selectionList(values, emptyText) {
  if (values.length === 0) return node('p', emptyText);

  const list = node('ul');
  for (const value of values) {
    list.append(node('li', value));
  }
  return list;
}

function createSelectionEditor(title, options, initialValues) {
  const selected = new Set(initialValues);
  const element = node('fieldset', undefined, 'profile-selection-editor');
  const label = node('label', `Choose ${title.toLowerCase()}`);
  const select = node('select');
  const list = node('ul');

  const addButton = button('Add', () => {
    if (!select.value) return;
    selected.add(select.value);
    update();
    select.focus();
  });

  function update() {
    const placeholder = node('option', 'Select an option');
    placeholder.value = '';
    select.replaceChildren(placeholder);
    addButton.disabled = true;

    for (const value of options) {
      if (selected.has(value)) continue;
      const option = node('option', value);
      option.value = value;
      select.append(option);
    }

    list.replaceChildren();
    for (const value of selected) {
      const row = node('li');
      const removeButton = button('Remove', () => {
        selected.delete(value);
        update();
        select.focus();
      });
      removeButton.setAttribute('aria-label', `Remove ${value}`);
      row.append(node('span', value), removeButton);
      list.append(row);
    }
  }

  select.addEventListener('change', () => {
    addButton.disabled = !select.value;
  });

  label.append(select);
  element.append(node('legend', title), label, addButton, list);
  update();

  return {
    element,
    getValues: () => [...selected],
    focus: () => select.focus(),
  };
}