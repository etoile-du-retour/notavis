import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { App } from './app';

describe('App', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
  });

  it('affiche le bouton qui ouvre le formulaire', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('main button')?.textContent).toContain('Laissez votre avis');
    expect(el.querySelector('app-feedback-dialog')).not.toBeNull();
  });

  it("affiche le logo et le nom de l'application dans l'en-tête", async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const entete = (fixture.nativeElement as HTMLElement).querySelector('header');
    expect(entete?.querySelector('img')?.getAttribute('src')).toBe('favicon.svg');
    expect(entete?.textContent).toContain('Notavis');
  });
});
