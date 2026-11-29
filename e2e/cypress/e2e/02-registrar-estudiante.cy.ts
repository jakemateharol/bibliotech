import { unico } from '../support/e2e';

describe('Flujo 2 · Registrar un estudiante (RN-02)', () => {
  it('registra un estudiante ACTIVO y queda disponible para prestar', () => {
    const dni = unico();
    cy.visit('/prestamos');

    cy.get('[data-cy=dni]').type(dni);
    cy.get('[data-cy=nombre]').type('Estudiante E2E');
    cy.get('[data-cy=btn-registrar-estudiante]').click();

    cy.get('[data-cy=mensaje-exito]').should('contain', 'ACTIVO');
    cy.get('[data-cy=select-estudiante]').find('option').should('contain', dni);
  });

  it('rechaza un DNI repetido con el mensaje del backend', () => {
    const dni = unico();
    cy.crearEstudianteApi(dni, 'Original');
    cy.visit('/prestamos');

    cy.get('[data-cy=dni]').type(dni);
    cy.get('[data-cy=nombre]').type('Duplicado');
    cy.get('[data-cy=btn-registrar-estudiante]').click();

    cy.get('[data-cy=mensaje-error]').should('contain', 'ya está registrado');
  });
});
