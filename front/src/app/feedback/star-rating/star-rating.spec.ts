import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { FormControl, ReactiveFormsModule } from '@angular/forms';

import { AUCUN_CHOIX, StarRating } from './star-rating';

@Component({
  imports: [ReactiveFormsModule, StarRating],
  template: `<app-star-rating [formControl]="note" question="Votre note ?" />`,
})
class Hote {
  readonly note = new FormControl(0, { nonNullable: true });
}

describe('StarRating', () => {
  async function creer() {
    const fixture = TestBed.createComponent(Hote);
    await fixture.whenStable();
    const el = fixture.nativeElement as HTMLElement;
    return {
      fixture,
      el,
      radios: () => Array.from(el.querySelectorAll<HTMLInputElement>('input[type=radio]')),
      legende: () => el.querySelector('.caption')?.textContent?.trim(),
    };
  }

  it('affiche la question, 5 étoiles et « Pas de choix sélectionné »', async () => {
    const { el, radios, legende } = await creer();
    expect(el.querySelector('legend')?.textContent).toContain('Votre note ?');
    expect(radios()).toHaveLength(5);
    expect(radios().some((r) => r.checked)).toBe(false);
    expect(legende()).toBe(AUCUN_CHOIX);
  });

  it('met à jour le contrôle quand on choisit une étoile', async () => {
    const { fixture, radios, legende } = await creer();
    radios()[3].click();
    await fixture.whenStable();
    expect(fixture.componentInstance.note.value).toBe(4);
    expect(legende()).toBe('Satisfait');
  });

  it('reflète la valeur écrite par le formulaire', async () => {
    const { fixture, radios, legende } = await creer();
    fixture.componentInstance.note.setValue(2);
    await fixture.whenStable();
    expect(radios()[1].checked).toBe(true);
    expect(legende()).toBe('Insatisfait');

    fixture.componentInstance.note.reset();
    await fixture.whenStable();
    expect(radios().some((r) => r.checked)).toBe(false);
    expect(legende()).toBe(AUCUN_CHOIX);
  });

  it('se désactive avec le contrôle', async () => {
    const { fixture, el } = await creer();
    fixture.componentInstance.note.disable();
    await fixture.whenStable();
    expect(el.querySelector('fieldset')?.disabled).toBe(true);
  });
});
