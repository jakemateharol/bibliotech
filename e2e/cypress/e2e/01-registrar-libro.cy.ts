import { unico } from '../support/e2e';

describe('Flujo 1 · Registrar un libro (RN-01)', () => {
  beforeEach(() => cy.visit('/libros'));

  it('registra un libro y aparece en el catálogo como DISPONIBLE', () => {
    const isbn = `978${unico()}`;
    const titulo = `Libro E2E ${isbn}`;

    cy.get('[data-cy=isbn]').type(isbn);
    cy.get('[data-cy=titulo]').type(titulo);
    cy.get('[data-cy=autor]').type('Autora Cypress');
    cy.get('[data-cy=ejemplares]').clear().type('2');
    cy.get('[data-cy=btn-registrar-libro]').click();

    cy.get('[data-cy=mensaje-exito]').should('contain', titulo);
    cy.get('[data-cy=tabla-libros]').contains('tr', isbn).should('contain', 'DISPONIBLE');
  });

  it('muestra las validaciones si falta el ISBN o los ejemplares son negativos', () => {
    cy.get('[data-cy=titulo]').type('Sin ISBN');
    cy.get('[data-cy=autor]').type('Nadie');
    cy.get('[data-cy=ejemplares]').clear().type('-1');
    cy.get('[data-cy=btn-registrar-libro]').click();

    cy.get('[data-cy=error-isbn]').should('be.visible');
    cy.get('[data-cy=error-ejemplares]').should('be.visible');
  });
});
