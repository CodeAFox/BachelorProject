import { button, node, shell } from './ui.js';
import { requestBackendProfile } from './api.js';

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
  let saved = {
    skills: user.skills ?? [],
    training: user.training ?? [],
  };

  const section = node(
    'section',
    undefined,
    editable ? 'my-profile-card' : 'employee-profile-card',
  );

  function remember(profile) {
    saved = {
      skills: profile.skills ?? [],
      training: profile.training ?? [],
    };

    user.skills = saved.skills;
    user.training = saved.training;
  }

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
      selectionList(
        saved.skills.map(skill => `${skill.name} — ${skill.level}`),
        'No skills selected.',
      ),
    );

    const training = node('section', undefined, 'profile-training-panel');
    training.append(
      node('h3', 'Completed training'),
      selectionList(
        saved.training.map(item => item.name),
        'No training selected.',
      ),
    );

    const panels = node('div', undefined, 'profile-selections-grid');
    panels.append(skills, training);
    section.replaceChildren(header, panels);
  }

  function editProfileSelections() {
    const skills = createSelectionEditor(
      'Skills',
      [...new Set([...skillOptions, ...saved.skills.map(item => item.name)])],
      saved.skills.map(item => item.name),
    );

    const trainings = createSelectionEditor(
      'Completed training',
      [...new Set([
        ...trainingOptions,
        ...saved.training.map(item => item.name),
      ])],
      saved.training.map(item => item.name),
    );

    const levels = new Map(
      saved.skills.map(skill => [skill.name, skill.level]),
    );

    const levelPanel = node('div');
    const error = node('p', undefined, 'error');
    error.setAttribute('role', 'alert');
    error.hidden = true;

    function showLevels() {
      levelPanel.replaceChildren();

      for (const name of skills.getValues()) {
        const label = node('label', `Level for ${name}`);
        const select = node('select');

        for (const level of ['LOW', 'MEDIUM', 'HIGH']) {
          const option = node('option', level);
          option.value = level;
          select.append(option);
        }

        select.value = levels.get(name) ?? 'LOW';
        levels.set(name, select.value);

        select.addEventListener('change', () => {
          levels.set(name, select.value);
        });

        label.append(select);
        levelPanel.append(label);
      }
    }

    // Refresh level controls after adding or removing a skill.
    skills.element.addEventListener('click', showLevels);
    showLevels();

    const save = button('Save changes', async () => {
      if (save.disabled) return;

      save.disabled = true;
      cancel.disabled = true;
      error.hidden = true;

      try {
        // Read current data first so retries do not duplicate saved entries.
        const current = await requestBackendProfile(`/employees/${user.id}`);

        const wantedSkills = skills.getValues();
        const wantedTraining = trainings.getValues();

        for (const skill of current.skills ?? []) {
          if (!wantedSkills.includes(skill.name)) {
            await requestBackendProfile(
              `/employees/${user.id}/skills/${skill.id}`,
              'DELETE',
            );
          }
        }

        for (const name of wantedSkills) {
          const previous = (current.skills ?? [])
            .find(skill => skill.name === name);

          const level = levels.get(name) ?? 'LOW';

          if (!previous) {
            await requestBackendProfile(
              `/employee/${user.id}/skills`,
              'POST',
              { id: 0, name, level },
            );
          } else if (previous.level !== level) {
            await requestBackendProfile(
              `/employees/${user.id}/skills/${previous.id}`,
              'PUT',
              { id: previous.id, name, level },
            );
          }
        }

        for (const training of current.training ?? []) {
          if (!wantedTraining.includes(training.name)) {
            await requestBackendProfile(
              `/employees/${user.id}/training/${training.id}`,
              'DELETE',
            );
          }
        }

        for (const name of wantedTraining) {
          if (!(current.training ?? []).some(item => item.name === name)) {
            await requestBackendProfile(
              `/employee/${user.id}/training`,
              'POST',
              {id: 0, name },
            );
          }
        }

        remember(await requestBackendProfile(`/employees/${user.id}`));
        showProfileSelections();
      } catch (failure) {
        error.textContent =
          `${failure.message} Some changes may already be saved. ` +
          'You can retry Save changes.';
        error.hidden = false;
      } finally {
        save.disabled = false;
        cancel.disabled = false;
      }
    });

    const cancel = button('Cancel', async () => {
      cancel.disabled = true;
      save.disabled = true;

      try {
        remember(await requestBackendProfile(`/employees/${user.id}`));
        showProfileSelections();
      } catch (failure) {
        error.textContent = failure.message;
        error.hidden = false;
        cancel.disabled = false;
        save.disabled = false;
      }
    });

    const actions = node('div', undefined, 'actions');
    actions.append(save, cancel);

    section.replaceChildren(
      node('h2', 'Edit profile'),
      skills.element,
      levelPanel,
      trainings.element,
      error,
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