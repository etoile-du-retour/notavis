import { defineConfig, devices } from '@playwright/test';

/** API Notavis en profil `test` (H2 en mémoire, comptes et feedbacks de data.sql). */
export const API_URL = 'http://localhost:8080';
/** Port dédié aux tests, pour ne pas réutiliser un `npm start` déjà lancé sur 4200. */
const FRONT_URL = 'http://localhost:4201';

const CI = !!process.env['CI'];
const MVNW = process.platform === 'win32' ? '..\\mvnw.cmd' : '../mvnw';

/**
 * Tests d'intégration du formulaire d'avis : le front Angular (ng serve, proxy vers 8080)
 * dialogue avec la vraie API. Les deux serveurs sont démarrés par Playwright,
 * ou réutilisés s'ils tournent déjà (hors CI).
 */
export default defineConfig({
  testDir: './e2e',
  forbidOnly: CI,
  retries: CI ? 1 : 0,
  // Un seul navigateur à la fois : la suite est courte, partage la base H2,
  // et plusieurs Chromium lancés en parallèle se bloquent sur certains postes Windows.
  workers: 1,
  reporter: [['list'], ['html', { open: CI ? 'never' : 'on-failure' }]],
  use: {
    baseURL: FRONT_URL,
    locale: 'fr-FR',
    trace: 'retain-on-failure',
    screenshot: 'only-on-failure',
  },
  projects: [{ name: 'chromium', use: { ...devices['Desktop Chrome'] } }],
  webServer: [
    {
      // spring-boot:test-run charge src/test/resources/data.sql
      command: `${MVNW} -B -ntp -f ../rest/pom.xml spring-boot:test-run -P test -Dspring-boot.run.profiles=test`,
      url: `${API_URL}/notavis/login`,
      reuseExistingServer: !CI,
      timeout: 300000,
      stdout: 'ignore',
      stderr: 'pipe',
      name: 'API',
    },
    {
      command: 'npx ng serve --port 4201',
      url: FRONT_URL,
      reuseExistingServer: !CI,
      timeout: 120000,
      name: 'Front',
    },
  ],
});
