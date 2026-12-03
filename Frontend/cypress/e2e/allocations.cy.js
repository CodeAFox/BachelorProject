describe('Project allocations', () => {
  it('updates remaining capacity after assigning Alex to a project', () => {
    cy.visit('http://127.0.0.1:8000/')
    cy.get('input[name="email"]').type('manager@example.com')
    cy.get('input[name="password"]').type('workspace-demo')
    cy.contains('button', /^Sign in$/).click()

    cy.contains('button', /^\+ Add project$/).click()
    cy.get('#project-name').type('Capacity test project')
    cy.contains('button', /^Choose employees$/).click()
    cy.get('input[aria-label="Select Alex Morgan"]').check()
    cy.contains('button', /^Confirm selection$/).click()

    cy.contains('label', 'Allocation (%) for Alex Morgan')
      .find('input[type="number"]')
      .clear()
      .type('25')
    cy.contains('button', /^Save project$/).click()

    cy.contains('button', /^View availability$/).click()
    cy.contains('table[aria-label="Employee capacity"] tbody tr', 'Alex Morgan')
      .within(() => {
        cy.get('td').eq(1).should('have.text', '25%')
        cy.get('td').eq(2).should('have.text', '75%')
      })
  })
})

it('blocks an allocation above the employee’s remaining capacity', () => {
  cy.visit('http://127.0.0.1:8000/')
  cy.get('input[name="email"]').type('manager@example.com')
  cy.get('input[name="password"]').type('workspace-demo')
  cy.contains('button', /^Sign in$/).click()

  function fillProject(name, percent) {
    cy.contains('button', /^\+ Add project$/).click()
    cy.get('#project-name').type(name)
    cy.contains('button', /^Choose employees$/).click()
    cy.get('input[aria-label="Select Alex Morgan"]').check()
    cy.contains('button', /^Confirm selection$/).click()
    cy.contains('label', 'Allocation (%) for Alex Morgan')
      .find('input[type="number"]')
      .clear()
      .type(String(percent))
  }

  fillProject('First allocation project', 25)
  cy.contains('button', /^Save project$/).click()
  cy.contains('h1', /^Dashboard$/).should('be.visible')

  fillProject('Over-capacity project', 80)
  cy.contains('button', /^Save project$/).click()

  cy.contains('h1', /^Add project$/).should('be.visible')
  cy.contains('label', 'Allocation (%) for Alex Morgan')
    .find('input[type="number"]')
    .should('have.attr', 'max', '75')
  cy.contains('label', 'Allocation (%) for Alex Morgan')
    .find('input[type="number"]')
    .should(($input) => {
      expect($input[0].validity.rangeOverflow).to.equal(true)
    })
})

it('replaces the old allocation when a project is edited', () => {
  cy.visit('http://127.0.0.1:8000/')
  cy.get('input[name="email"]').type('manager@example.com')
  cy.get('input[name="password"]').type('workspace-demo')
  cy.contains('button', /^Sign in$/).click()

  cy.contains('button', /^\+ Add project$/).click()
  cy.get('#project-name').type('Allocation edit test')
  cy.contains('button', /^Choose employees$/).click()
  cy.get('input[aria-label="Select Alex Morgan"]').check()
  cy.contains('button', /^Confirm selection$/).click()

  const alexAllocation = () =>
    cy.contains('label', 'Allocation (%) for Alex Morgan')
      .find('input[type="number"]')

  alexAllocation().clear().type('25')
  cy.contains('button', /^Save project$/).click()
  cy.contains('nav button', /^Projects$/).click()
  cy.get('button[aria-label="Edit Allocation edit test"]').click()

  alexAllocation().should('have.value', '25')
  alexAllocation().clear().type('100')
  cy.contains('button', /^Save changes$/).click()

  cy.contains('nav button', /^Back to Dashboard$/).click()
  cy.contains('button', /^View availability$/).click()
  cy.contains('table[aria-label="Employee capacity"] tbody tr', 'Alex Morgan')
    .within(() => {
      cy.get('td').eq(1).should('have.text', '100%')
      cy.get('td').eq(2).should('have.text', '0%')
    })
})