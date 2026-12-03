import { button, node, shell } from './ui.js';

const sampleWeek = '2026-10-05';

const sampleEmployees = [
  {
    name: 'Alex Morgan',
    position: 'Developer',
    days: ['Free', 'Busy', 'Busy', 'Free', 'Free'],
  },
  {
    name: 'Jamie Lee',
    position: '',
    days: ['Busy', 'Free', 'Free', 'Busy', 'Free'],
  },
  {
    name: 'Sam Taylor',
    position: '',
    days: ['Free', 'Free', 'Busy', 'Busy', 'Free'],
  },
];

function createSelect(label, options) {
  const wrapper = node('label', label);
  const field = node('select');

  for (const [value, text] of options) {
    const option = node('option', text);
    option.value = value;
    field.append(option);
  }

  wrapper.append(field);
  return { wrapper, field };
}

export function renderAvailability(user, onBack, navigation) {
  if (user.role !== 'manager') return;

  const { sidebar, main } = shell(
    'Employee availability',
    'Manager account',
    true,
  );
  main.classList.add('availability-page');

  const dashboardButton = [...navigation.querySelectorAll('button')]
    .find((control) => control.textContent === 'Dashboard');
  dashboardButton?.replaceWith(button('Dashboard', onBack));

  const employeesButton = [...navigation.querySelectorAll('button')]
    .find((control) => control.textContent === 'Employees');
  employeesButton?.setAttribute('aria-current', 'page');

  sidebar.append(navigation);
  main.append(node('p', 'Manager • Employees', 'availability-caption'));

  const employee = createSelect('Filter by employee', [
    ['', 'All employees'],
    ...sampleEmployees.map(({ name }) => [name, name]),
  ]);

  const position = createSelect('Position', [
    ['', 'All'],
    ['Developer', 'Developer'],
  ]);

  let selectedEmployee = '';
  let selectedPosition = '';

  function applyFilters() {
    selectedEmployee = employee.field.value;
    selectedPosition = position.field.value;
    renderRows();
  }

  const filters = node('div', undefined, 'actions availability-controls');
  filters.append(
    position.wrapper,
    button('Apply filters', applyFilters),
    button('Clear filters', () => {
      employee.field.value = '';
      position.field.value = '';
      applyFilters();
    }),
  );

  main.append(employee.wrapper, filters);

  const dateInput = node('input');
  dateInput.type = 'date';
  dateInput.tabIndex = -1;
  dateInput.setAttribute('aria-label', 'Choose a date in the week');

  const weekButton = button('', () => {
    if (typeof dateInput.showPicker === 'function') {
      dateInput.showPicker();
    } else {
      dateInput.classList.add('availability-date-visible');
      dateInput.tabIndex = 0;
      dateInput.focus();
    }
  });

  const datePicker = node('div', undefined, 'availability-date');
  datePicker.append(weekButton, dateInput);

  const weekControls = node('div', undefined, 'actions availability-controls');
  weekControls.append(
    button('Previous week', () => shiftWeek(-7)),
    datePicker,
    button('Next week', () => shiftWeek(7)),
  );
  main.append(weekControls);

  const table = node('table');
  table.setAttribute('aria-label', 'Employee availability');

  const header = table.createTHead().insertRow();
  for (const title of ['Employee', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri']) {
    const cell = node('th', title);
    cell.scope = 'col';
    header.append(cell);
  }

  const body = table.createTBody();
  const tableWrapper = node('div', undefined, 'table-wrap availability-table');
  tableWrapper.append(table);

  main.append(
    tableWrapper,
    node(
      'p',
      'Calendar key: Free = available; Busy = assigned or unavailable.',
      'availability-caption',
    ),
  );

  function showEmptyMessage(text) {
    const cell = node('td', text);
    cell.colSpan = 6;
    body.insertRow().append(cell);
  }

  function renderRows() {
    body.replaceChildren();

    if (dateInput.value !== sampleWeek) {
      showEmptyMessage('No availability data for this week.');
      return;
    }

    const matches = sampleEmployees.filter(({ name, position }) =>
      (!selectedEmployee || name === selectedEmployee) &&
      (!selectedPosition || position === selectedPosition),
    );

    if (matches.length === 0) {
      showEmptyMessage('No employees match these filters.');
      return;
    }

    for (const { name, days } of matches) {
      const row = body.insertRow();
      const employeeName = node('th', name);
      employeeName.scope = 'row';
      row.append(employeeName, ...days.map((status) => node('td', status)));
    }
  }

  function showWeek(date) {
    const daysSinceMonday = (date.getUTCDay() + 6) % 7;
    date.setUTCDate(date.getUTCDate() - daysSinceMonday);
    dateInput.valueAsDate = date;

    const friday = new Date(date);
    friday.setUTCDate(friday.getUTCDate() + 4);

    const formatter = new Intl.DateTimeFormat('en-GB', {
      day: 'numeric',
      month: 'long',
      timeZone: 'UTC',
    });

    weekButton.textContent = formatter.formatRange(date, friday);
    renderRows();
  }

  function shiftWeek(days) {
    const date = dateInput.valueAsDate || new Date(sampleWeek);
    date.setUTCDate(date.getUTCDate() + days);
    showWeek(date);
  }

  dateInput.addEventListener('change', () => {
    showWeek(dateInput.valueAsDate || new Date(sampleWeek));
  });

  showWeek(new Date(sampleWeek));
}