import { unico } from '../support/e2e';

describe('Flujo 3 · Prestar y devolver un libro (RN-03 / RN-04)', () => {
  it('al prestar baja un ejemplar y al devolver se restituye', () => {
    const sufijo = unico();
    cy.crearLibroApi(`979${sufijo}`, `Prestable ${sufijo}`, 1).then((libroId) => {
      cy.crearEstudianteApi(`8${sufijo}`, `Lector ${sufijo}`).then((estudianteId) => {
        cy.visit('/prestamos');
        cy.get('[data-cy=select-estudiante]').select(`8${sufijo} · Lector ${sufijo} (ACTIVO)`);
        cy.get('[data-cy=select-libro]').find('option').contains(`Prestable ${sufijo}`).then((opcion) => {
          cy.get('[data-cy=select-libro]').select(opcion.text());
        });
        cy.get('[data-cy=btn-prestar]').click();

        cy.get('[data-cy=mensaje-exito]').should('contain', 'Quedan 0 ejemplares');
        cy.request(`/api/libros/${libroId}`).its('body.estado').should('eq', 'NO_DISPONIBLE');

        cy.get('[data-cy=tabla-prestamos]').contains('tr', `Prestable ${sufijo}`).find('[data-cy=btn-devolver]').click();
        cy.get('[data-cy=mensaje-exito]').should('contain', 'devuelto');
        cy.request(`/api/libros/${libroId}`).its('body.ejemplaresDisponibles').should('eq', 1);
        expect(estudianteId).to.be.a('number');
      });
    });
  });

  it('rechaza el préstamo de un libro sin ejemplares', () => {
    const sufijo = unico();
    cy.crearLibroApi(`977${sufijo}`, `Agotado ${sufijo}`, 0);
    cy.crearEstudianteApi(`7${sufijo}`, `Lector ${sufijo}`);
    cy.visit('/prestamos');

    cy.get('[data-cy=select-estudiante]').select(`7${sufijo} · Lector ${sufijo} (ACTIVO)`);
    cy.get('[data-cy=select-libro]').find('option').contains(`Agotado ${sufijo}`).then((opcion) => {
      cy.get('[data-cy=select-libro]').select(opcion.text());
    });
    cy.get('[data-cy=btn-prestar]').click();

    cy.get('[data-cy=mensaje-error]').should('contain', 'no tiene ejemplares');
  });
});
