describe('Product Import Flow', () => {
  it('uploads a product file and shows success', () => {
    cy.visit('/login');
    cy.get('input[name=username]').type('admin');
    cy.get('input[name=password]').type('Admin@123');
    cy.get('button[type=submit]').click();
    cy.location('pathname').should('eq', '/invoices');

    cy.visit('/products/import');
    cy.get('input[type=file]').attachFile('products_import_template.csv');
    cy.intercept('POST', '/api/products/import').as('import');
    cy.get('button').contains('Upload').click();
    cy.wait('@import').its('response.statusCode').should('eq', 200);
    cy.get('body').should('contain', 'Products imported successfully');
  });
});
