import { APIRequestContext, Locator, Page, expect, test } from '@playwright/test';

import { API_URL } from '../playwright.config';

/** Feedback tel que renvoyé par `GET /feedback/all`. */
interface Feedback {
  librairie: string;
  noteComposants: number;
  noteDocumentation: number;
  commentaire: string;
  applicationUtilisatrice?: string | null;
  idTicketJira?: string | null;
}

const QUESTION_COMPOSANTS = 'Comment évaluez-vous la qualité de nos composants ?';
const QUESTION_SITE = 'Comment évaluez-vous la qualité de notre site ?';
const NOTE_MANQUANTE = 'Veuillez sélectionner une note.';

/** Admin de data.sql, en HTTP Basic (activé en profil test). */
const ADMIN = 'Basic ' + Buffer.from('admin:password').toString('base64');

async function feedbacksEnregistres(request: APIRequestContext): Promise<Feedback[]> {
  const reponse = await request.get(`${API_URL}/feedback/all`, {
    headers: { Authorization: ADMIN, Accept: 'application/json' },
  });
  expect(reponse.status()).toBe(200);
  return reponse.json();
}

async function ouvrirFormulaire(page: Page): Promise<Locator> {
  await page.goto('/');
  await page.getByRole('button', { name: 'Laissez votre avis' }).click();
  const dialog = page.getByRole('dialog', { name: 'Laissez votre avis' });
  await expect(dialog).toBeVisible();
  return dialog;
}

function note(dialog: Locator, question: string): Locator {
  return dialog.getByRole('group', { name: question });
}

/** Choisit une note en cliquant sur l'étoile, comme un utilisateur. */
async function noter(dialog: Locator, question: string, valeur: number): Promise<void> {
  await note(dialog, question)
    .locator('label.star')
    .nth(valeur - 1)
    .click();
}

test.describe("Formulaire d'avis", () => {
  test("enregistre l'avis dans l'API et affiche un remerciement", async ({ page, request }) => {
    const commentaire = `Avis Playwright ${Date.now()}`;
    const dialog = await ouvrirFormulaire(page);

    await noter(dialog, QUESTION_COMPOSANTS, 4);
    await noter(dialog, QUESTION_SITE, 2);
    await dialog
      .getByLabel('Avez-vous des commentaires ou des suggestions à nous faire ?')
      .fill(`  ${commentaire}  `);

    const envoi = page.waitForResponse((r) => r.url().endsWith('/feedback/addFeedback'));
    await dialog.getByRole('button', { name: 'Valider' }).click();
    expect((await envoi).status()).toBe(201);

    await expect(dialog.getByRole('status')).toContainText('Merci pour votre avis !');

    // L'avis est bien en base, avec les entrées du composant et le commentaire nettoyé
    const enregistre = (await feedbacksEnregistres(request)).find(
      (f) => f.commentaire === commentaire,
    );
    expect(enregistre).toMatchObject({
      librairie: 'notavis-demo',
      applicationUtilisatrice: 'front-demo',
      noteComposants: 4,
      noteDocumentation: 2,
    });

    await dialog.getByRole('button', { name: 'Fermer' }).last().click();
    await expect(dialog).toBeHidden();
  });

  test("n'envoie rien tant que les deux notes ne sont pas choisies", async ({ page }) => {
    const appels: string[] = [];
    page.on('request', (r) => {
      if (r.url().includes('/feedback/')) appels.push(r.url());
    });
    const dialog = await ouvrirFormulaire(page);

    await dialog.getByRole('button', { name: 'Valider' }).click();
    await expect(note(dialog, QUESTION_COMPOSANTS)).toContainText(NOTE_MANQUANTE);
    await expect(note(dialog, QUESTION_SITE)).toContainText(NOTE_MANQUANTE);

    await noter(dialog, QUESTION_COMPOSANTS, 5);
    await dialog.getByRole('button', { name: 'Valider' }).click();
    await expect(note(dialog, QUESTION_COMPOSANTS)).not.toContainText(NOTE_MANQUANTE);
    await expect(note(dialog, QUESTION_SITE)).toContainText(NOTE_MANQUANTE);

    expect(appels).toEqual([]);
  });

  test('affiche le libellé de la note survolée puis choisie', async ({ page }) => {
    const dialog = await ouvrirFormulaire(page);
    const composants = note(dialog, QUESTION_COMPOSANTS);
    const etoiles = composants.locator('label.star');

    await expect(composants).toContainText('Pas de choix sélectionné');
    await etoiles.nth(0).hover();
    await expect(composants).toContainText('Très insatisfait');
    await etoiles.nth(2).click();
    await dialog.getByRole('heading', { name: 'Laissez votre avis' }).hover();
    await expect(composants).toContainText('Moyen');
  });

  test('conserve la saisie et affiche une erreur si l’API échoue', async ({ page }) => {
    await page.route('**/feedback/addFeedback', (route) => route.fulfill({ status: 500 }));
    const dialog = await ouvrirFormulaire(page);
    const commentaire = dialog.getByLabel(
      'Avez-vous des commentaires ou des suggestions à nous faire ?',
    );

    await noter(dialog, QUESTION_COMPOSANTS, 3);
    await noter(dialog, QUESTION_SITE, 3);
    await commentaire.fill('Ne doit pas être perdu');
    await dialog.getByRole('button', { name: 'Valider' }).click();

    await expect(dialog.getByRole('alert')).toHaveText(
      "Votre avis n'a pas pu être envoyé. Veuillez réessayer.",
    );
    await expect(commentaire).toHaveValue('Ne doit pas être perdu');
    await expect(commentaire).toBeEnabled();
    await expect(
      note(dialog, QUESTION_COMPOSANTS).getByRole('radio', { name: /^3 sur 5/ }),
    ).toBeChecked();
  });

  test('se ferme avec Échap et repart vide à la réouverture', async ({ page }) => {
    const dialog = await ouvrirFormulaire(page);
    const commentaire = dialog.getByLabel(
      'Avez-vous des commentaires ou des suggestions à nous faire ?',
    );
    await noter(dialog, QUESTION_COMPOSANTS, 2);
    await commentaire.fill('Brouillon');

    await page.keyboard.press('Escape');
    await expect(dialog).toBeHidden();

    await page.getByRole('button', { name: 'Laissez votre avis' }).click();
    await expect(dialog).toBeVisible();
    await expect(commentaire).toHaveValue('');
    await expect(
      note(dialog, QUESTION_COMPOSANTS).getByRole('radio', { checked: true }),
    ).toHaveCount(0);
  });

  test('se ferme avec le bouton × et par un clic sur le fond', async ({ page }) => {
    const dialog = await ouvrirFormulaire(page);
    await dialog.getByRole('button', { name: 'Fermer' }).click();
    await expect(dialog).toBeHidden();

    await page.getByRole('button', { name: 'Laissez votre avis' }).click();
    await expect(dialog).toBeVisible();
    await page.mouse.click(5, 5); // hors du panneau : sur le fond (::backdrop) du <dialog>
    await expect(dialog).toBeHidden();
  });
});
