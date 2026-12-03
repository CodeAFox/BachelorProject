describe('Add Project', () => {
  it('lets a manager create a project and see it in the project list', () => {
    cy.visit('http://127.0.0.1:8000/')
    cy.get('input[name="email"]').type('manager@example.com')
    cy.get('input[name="password"]').type('workspace-demo')
    cy.contains('button', /^Sign in$/).click()

    cy.contains('button', /^\+ Add project$/).click()
    cy.contains('h1', /^Add project$/).should('be.visible')

    const projectName = `Cypress test project ${Date.now()}`
    cy.get('#project-name').type(projectName)
    cy.get('#project-description').type('Created by the Add Project test.')
    cy.contains('button', /^Save project$/).click()

    cy.get('h1').should('have.text', 'Dashboard')
    cy.contains('nav button', /^Projects$/).click()
    cy.contains('h1', /^Projects$/).should('be.visible')
    cy.contains('table[aria-label="Projects"] tbody tr', projectName)
      .should('be.visible')
      .and('contain.text', 'Unassigned')
  })
})

it('rejects a project name containing only spaces', () => {
  cy.visit('http://127.0.0.1:8000/')
  cy.get('input[name="email"]').type('manager@example.com')
  cy.get('input[name="password"]').type('workspace-demo')
  cy.contains('button', /^Sign in$/).click()

  cy.contains('button', /^\+ Add project$/).click()
  cy.get('#project-name').type('   ')
  cy.contains('button', /^Save project$/).click()

  cy.contains('[role="alert"]', 'Enter a project name.').should('be.visible')
  cy.contains('h1', /^Add project$/).should('be.visible')
})

it('discards the draft when the manager cancels', () => {
  cy.visit('http://127.0.0.1:8000/')
  cy.get('input[name="email"]').type('manager@example.com')
  cy.get('input[name="password"]').type('workspace-demo')
  cy.contains('button', /^Sign in$/).click()

  cy.contains('button', /^\+ Add project$/).click()
  const draftName = `Cancelled project ${Date.now()}`
  cy.get('#project-name').type(draftName)
  cy.contains('button', /^Cancel$/).click()

  cy.contains('h1', /^Dashboard$/).should('be.visible')
  cy.contains('nav button', /^Projects$/).click()
  cy.get('table[aria-label="Projects"]').should('be.visible')
  cy.contains('table[aria-label="Projects"] tbody td', draftName)
    .should('not.exist')
})

it('finds a project by a partial name regardless of capitalization', () => {
  cy.visit('http://127.0.0.1:8000/')
  cy.get('input[name="email"]').type('manager@example.com')
  cy.get('input[name="password"]').type('workspace-demo')
  cy.contains('button', /^Sign in$/).click()
  cy.contains('nav button', /^Projects$/).click()

  cy.get('#project-search').type('REDESIGN')

  cy.get('table[aria-label="Projects"] tbody tr')
    .should('have.length', 1)
        .and('contain.text', 'Website redesign')
    cy.get('#project-search').clear().type('no-such-project-123')
cy.contains('No projects match your search.').should('be.visible')

cy.get('#project-search').clear()
cy.contains('table[aria-label="Projects"] tbody td', 'Website redesign')
        .should('be.visible')
})

it('shows the selected project’s details', () => {
  cy.visit('http://127.0.0.1:8000/')
  cy.get('input[name="email"]').type('manager@example.com')
  cy.get('input[name="password"]').type('workspace-demo')
  cy.contains('button', /^Sign in$/).click()
  cy.contains('nav button', /^Projects$/).click()

  cy.get('button[aria-label="View details for Website redesign"]').click()

  cy.get('dialog[open]').within(() => {
    cy.contains('h2', 'Website redesign').should('be.visible')
    cy.contains('p', 'Customer website refresh').should('be.visible')
    cy.contains('button', /^Close$/).click()
  })

  cy.get('dialog[open]').should('not.exist')
})

describe('Project form and navigation', () => {
  function signInAs(email) {
    cy.visit('http://127.0.0.1:8000/')
    cy.get('input[name="email"]').type(email)
    cy.get('input[name="password"]').type('workspace-demo')
    cy.contains('button', /^Sign in$/).click()
    cy.contains('h1', /^Dashboard$/).should('be.visible')
  }

  it('blocks saving when the project name is empty', () => {
    signInAs('manager@example.com')
    cy.contains('button', /^\+ Add project$/).click()
    cy.contains('button', /^Save project$/).click()

    cy.get('#project-name').should(($input) => {
      expect($input[0].validity.valueMissing).to.equal(true)
    })
    cy.contains('h1', /^Add project$/).should('be.visible')
  })

  it('saves a project without a description', () => {
    signInAs('manager@example.com')
    cy.contains('button', /^\+ Add project$/).click()

    const name = `Project without description ${Date.now()}`
    cy.get('#project-name').type(name)
    cy.contains('button', /^Save project$/).click()

    cy.contains('h1', /^Dashboard$/).should('be.visible')
    cy.contains('nav button', /^Projects$/).click()

    cy.contains('table[aria-label="Projects"] tbody tr', name).within(() => {
      cy.contains('button', /^View details$/).click()
    })

    cy.get('dialog[open]').within(() => {
      cy.contains('h2', name).should('be.visible')
      cy.contains('p', 'No description available.').should('be.visible')
    })
  })

  it('shows only assigned projects on the employee Projects page', () => {
    signInAs('alex@example.com')
    cy.contains('nav button', /^Projects$/).click()

    cy.contains('h1', /^Projects$/).should('be.visible')
    cy.contains('p', /^My assigned projects$/).should('be.visible')
    cy.get('table[aria-label="Projects"] tbody tr').should('have.length', 2)
    cy.contains('td', /^Website redesign$/).should('be.visible')
    cy.contains('td', /^Internal portal$/).should('be.visible')
    cy.contains('td', /^Mobile app$/).should('not.exist')
  })

  it('returns to the dashboard from the Projects page', () => {
    signInAs('manager@example.com')
    cy.contains('nav button', /^Projects$/).click()
    cy.contains('h1', /^Projects$/).should('be.visible')

    cy.contains('nav button', /^Back to Dashboard$/).click()
    cy.contains('h1', /^Dashboard$/).should('be.visible')
  })
})