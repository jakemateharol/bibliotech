/// <reference types="cypress" />

/** Sufijo único por ejecución para que ISBN y DNI no choquen con datos anteriores. */
export const unico = (): string => `${Date.now()}`.slice(-8);

declare global {
  // eslint-disable-next-line @typescript-eslint/no-namespace
  namespace Cypress {
    interface Chainable {
      crearLibroApi(isbn: string, titulo: string, ejemplares: number): Chainable<number>;
      crearEstudianteApi(dni: string, nombre: string): Chainable<number>;
    }
  }
}

Cypress.Commands.add('crearLibroApi', (isbn: string, titulo: string, ejemplares: number) =>
  cy
    .request('POST', '/api/libros', { isbn, titulo, autor: 'Autor E2E', ejemplaresDisponibles: ejemplares })
    .its('body.id'),
);

Cypress.Commands.add('crearEstudianteApi', (dni: string, nombre: string) =>
  cy.request('POST', '/api/estudiantes', { dni, nombre }).its('body.id'),
);
