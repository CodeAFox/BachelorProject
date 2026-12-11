const managerEmail = 'manager@example.com'
const employeeEmail = 'alex@example.com'
const demoPassword = 'workspace-demo'
const skill = 'JavaScript'
const training = 'Test Automation Workshop'

function signIn(email) {
  cy.get('input[name="email"]').type(email)
  cy.get('input[name="password"]').type(demoPassword, { log: false })
  cy.contains('button', /^Sign in$/).click()
  cy.contains('h1', /^Dashboard$/).should('be.visible')
}

function openProfileFromSidebar(email) {
  cy.contains('nav button', /^My Profile$/).click()
  cy.contains('h1', /^My Profile$/).should('be.visible')
  cy.get('.my-profile-details').should('contain.text', email)
}

function startEditing() {
  cy.contains('button', /^Edit profile$/).click()
}

function addSelection(section, value) {
  cy.contains('legend', section).closest('fieldset').within(() => {
    cy.get('select').select(value)
    cy.contains('button', /^Add$/).click()
  })
}

describe('My Profile (demo mode)', () => {
  beforeEach(() => {
  cy.visit('http://localhost:8000')
})

  it('opens the employee’s own profile from the dashboard shortcut', () => {
    signIn(employeeEmail)

    cy.contains('main button', /^My Profile$/).click()

    cy.contains('h1', /^My Profile$/).should('be.visible')
    cy.get('.my-profile-details').should('contain.text', employeeEmail)
    cy.contains('button', /^Edit profile$/).should('be.visible')
  })

  it('lets a manager save a skill and completed training and keeps both after reload', () => {
    signIn(managerEmail)
    openProfileFromSidebar(managerEmail)
    startEditing()
    addSelection('Skills', skill)
    addSelection('Completed training', training)
    cy.contains('button', /^Save changes$/).click()

    cy.get('.profile-skills-panel').should('contain.text', skill)
    cy.get('.profile-training-panel').should('contain.text', training)

    cy.reload()
    cy.contains('h1', /^Dashboard$/).should('be.visible')
    openProfileFromSidebar(managerEmail)

    cy.get('.profile-skills-panel').should('contain.text', skill)
    cy.get('.profile-training-panel').should('contain.text', training)
  })

  it('discards an unsaved skill when the employee cancels', () => {
    signIn(employeeEmail)
    openProfileFromSidebar(employeeEmail)
    startEditing()
    addSelection('Skills', skill)
    cy.contains('button', /^Cancel$/).click()

    cy.get('.profile-skills-panel').should('not.contain.text', skill)
  })

  it('lets a manager view the employee’s saved skill and training', () => {
    signIn(employeeEmail)
    openProfileFromSidebar(employeeEmail)
    startEditing()
    addSelection('Skills', skill)
    addSelection('Completed training', training)
    cy.contains('button', /^Save changes$/).click()

    cy.contains('nav button', /^Sign out$/).click()
    cy.contains('dialog button', /^Sign out now$/).click()
    cy.contains('h1', /^Sign in$/).should('be.visible')

    signIn(managerEmail)
    cy.contains('nav button', /^Employees$/).click()
    cy.get('button[aria-label="View profile for Alex Morgan"]').click()

    cy.contains('h1', /^Employee profile$/).should('be.visible')
    cy.get('.profile-skills-panel').should('contain.text', skill)
    cy.get('.profile-training-panel').should('contain.text', training)
    cy.contains('button', /^Edit profile$/).should('not.exist')
  })
})