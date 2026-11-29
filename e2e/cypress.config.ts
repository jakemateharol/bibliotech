import { defineConfig } from 'cypress';

export default defineConfig({
  e2e: {
    // Frontend (ng serve o contenedor nginx). La API se alcanza por el mismo origen en /api.
    baseUrl: process.env['CYPRESS_BASE_URL'] ?? 'http://localhost:4200',
    specPattern: 'cypress/e2e/**/*.cy.ts',
    supportFile: 'cypress/support/e2e.ts',
    video: false,
    viewportWidth: 1280,
    viewportHeight: 900,
  },
});
