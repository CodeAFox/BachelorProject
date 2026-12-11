describe('Workspace login', () => {
  it('lets a manager sign in and reach the dashboard', () => {
    cy.visit('http://127.0.0.1:8000/')
    cy.get('input[name="email"]').type('manager@example.com')
    cy.get('input[name="password"]').type('workspace-demo')
    cy.contains('button', /^Sign in$/).click()
    cy.contains('h1', /^Dashboard$/).should('be.visible')
  })
})

it('shows an error when the manager enters a wrong password', () => {
  cy.visit('http://127.0.0.1:8000/')
  cy.get('input[name="email"]').type('manager@example.com')
  cy.get('input[name="password"]').type('wrong-password')
  cy.contains('button', /^Sign in$/).click()
  cy.contains('[role="alert"]', 'Email or password is incorrect.')
    .should('be.visible')
})

it('shows the employee their assigned projects', () => {
  cy.visit('http://127.0.0.1:8000/')
  cy.get('input[name="email"]').type('alex@example.com')
  cy.get('input[name="password"]').type('workspace-demo')
  cy.contains('button', /^Sign in$/).click()

  cy.contains('h2', /^My assigned projects$/).should('be.visible')
  cy.contains('td', /^Website redesign$/).should('be.visible')
  cy.contains('td', /^Mobile app$/).should('not.exist')
})

it('keeps the manager signed out after refreshing', () => {
  cy.visit('http://127.0.0.1:8000/')
  cy.get('input[name="email"]').type('manager@example.com')
  cy.get('input[name="password"]').type('workspace-demo')
  cy.contains('button', /^Sign in$/).click()
  cy.contains('h1', /^Dashboard$/).should('be.visible')

  cy.contains('button', /^Sign out$/).click()
  cy.contains('dialog button', /^Sign out now$/).click()
  cy.contains('h1', /^Sign in$/).should('be.visible')

  cy.reload()
  cy.contains('h1', /^Sign in$/).should('be.visible')
})