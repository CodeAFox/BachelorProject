describe('Employees page', () => {
  const directory = 'table[aria-label="Employees"]'

  function signIn(email, password) {
    cy.get('input[name="email"]').type(email)
    cy.get('input[name="password"]').type(password, { log: false })
    cy.contains('button', /^Sign in$/).click()
    cy.contains('h1', /^Dashboard$/).should('be.visible')
  }

  function openAddEmployee() {
    cy.contains('button', /^\+ Add employee$/).click()
    cy.contains('h1', /^Add employee$/).should('be.visible')
    cy.contains('label', /^Full name$/).find('input').type('Taylor Test')
    cy.contains('label', /^Email$/).find('input').type('taylor.test@example.com')
    cy.contains('label', /^Position/).find('select').select('Developer')
  }

  beforeEach(() => {
    cy.visit('http://127.0.0.1:8000/')
    signIn('manager@example.com', 'workspace-demo')
    cy.contains('nav button', /^Employees$/).click()
    cy.contains('h1', /^Employees$/).should('be.visible')
  })

  it('filters employees by name and position, then clears the filters', () => {
    cy.contains('label', /^Search employees$/).find('input').type('Jamie')
    cy.get('select[aria-label="Position"]').select('Designer')
    cy.contains('button', /^Apply filters$/).click()

    cy.get(`${directory} tbody tr`).should('have.length', 1)
      .and('contain.text', 'Jamie Lee')

    cy.contains('button', /^Clear filters$/).click()
    cy.get(`${directory} tbody tr`).should('have.length', 3)
  })

  it('toggles password visibility and shows the weak-password error below the field', () => {
    openAddEmployee()
    cy.get('#initial-password').should('have.attr', 'type', 'password')
    cy.get('#initial-password').type('short', { log: false })

    cy.get('button[aria-label="Show password"]').click()
    cy.get('#initial-password').should('have.attr', 'type', 'text')
    cy.get('button[aria-label="Hide password"]').click()
    cy.get('#initial-password').should('have.attr', 'type', 'password')

    cy.contains('button', /^Save employee$/).click()

    cy.get('.employee-password-field #initial-password-error')
      .should('be.visible')
      .and('have.text', 'Password too weak')
    cy.contains('h1', /^Add employee$/).should('be.visible')
  })

  it('creates an employee who can sign in with their initial password', () => {
    const password = 'Demo river lantern 42'

    openAddEmployee()
    cy.get('#initial-password').type(password, { log: false })
    cy.contains('button', /^Save employee$/).click()

    cy.contains(`${directory} tbody tr`, 'Taylor Test')
      .should('be.visible')
      .and('contain.text', 'Developer')

    cy.contains('nav button', /^Sign out$/).click()
    cy.contains('dialog button', /^Sign out now$/).click()
    cy.contains('h1', /^Sign in$/).should('be.visible')

    signIn('taylor.test@example.com', password)
    cy.contains('aside', 'Employee account').should('be.visible')
    cy.contains('main', 'taylor.test@example.com').should('be.visible')
  })
    it('rejects an email that already belongs to an employee', () => {
  openAddEmployee()

  cy.contains('label', /^Email$/).find('input')
    .clear()
    .type('alex@example.com')
  cy.get('#initial-password').type('Demo river lantern 42', { log: false })

  cy.contains('button', /^Save employee$/).click()

  cy.contains('[role="alert"]', /already exists/i).should('be.visible')
  cy.contains('h1', /^Add employee$/).should('be.visible')

  cy.contains('button', /^Cancel$/).click()
  cy.get(`${directory} tbody tr`).should('have.length', 3)
  cy.contains(`${directory} tbody td`, /^Taylor Test$/).should('not.exist')
    })
    

      it('discards the employee draft when the manager cancels', () => {
    openAddEmployee()
    cy.get('#initial-password').type('Demo river lantern 42', { log: false })
    cy.contains('button', /^Cancel$/).click()

    cy.contains('h1', /^Employees$/).should('be.visible')
    cy.get(`${directory} tbody tr`).should('have.length', 3)
    cy.contains(`${directory} tbody td`, /^Taylor Test$/).should('not.exist')
  })

  it('requires a position and offers the existing positions', () => {
    cy.contains('button', /^\+ Add employee$/).click()
    cy.contains('label', /^Full name$/).find('input').type('Taylor Test')
    cy.contains('label', /^Email$/).find('input').type('taylor.test@example.com')
    cy.get('#initial-password').type('Demo river lantern 42', { log: false })

    cy.get('form select').should(($select) => {
  expect($select[0].validity.valueMissing).to.equal(true)
})
    cy.get('form select option:enabled').should(($options) => {
      const positions = [...$options].map((option) => option.value)
      expect(positions).to.have.members(['Designer', 'Developer'])
    })

    cy.contains('button', /^Save employee$/).click()

    cy.get('form select').should(($select) => {
      expect($select[0].validity.valueMissing).to.equal(true)
    })
    cy.contains('h1', /^Add employee$/).should('be.visible')
  })

  it('shows the selected employee’s profile and assigned projects', () => {
    cy.get('button[aria-label="View profile for Alex Morgan"]').click()

    cy.contains('h1', /^Employee profile$/).should('be.visible')
    cy.contains('main p', 'Full name: Alex Morgan').should('be.visible')
    cy.contains('main p', 'Email: alex@example.com').should('be.visible')
    cy.contains('main p', 'Position: Developer').should('be.visible')
   cy.contains('.employee-profile-projects li > span:first-child', /^Website redesign$/)
  .should('be.visible')

cy.contains('.employee-profile-projects li > span:first-child', /^Internal portal$/)
  .should('be.visible')

cy.contains('.employee-profile-projects li > span:first-child', /^Mobile app$/)
  .should('not.exist')

    cy.contains('button', /^Back to Employees$/).click()
    cy.contains('h1', /^Employees$/).should('be.visible')
  })

  it('shows an empty result when no employee matches the search', () => {
    cy.contains('label', /^Search employees$/).find('input')
      .type('no-such-employee')
    cy.contains('button', /^Apply filters$/).click()

    cy.contains(directory, 'No employees match your filters.').should('be.visible')

    cy.contains('button', /^Clear filters$/).click()
    cy.get(`${directory} tbody tr`).should('have.length', 3)
  })
})

