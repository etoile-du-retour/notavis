import { ChangeDetectionStrategy, Component, computed, forwardRef, input, signal } from '@angular/core';
import { ControlValueAccessor, NG_VALUE_ACCESSOR } from '@angular/forms';

let nextId = 0;

/** Libellés affichés sous les étoiles, de 1 à 5. */
export const LIBELLES_NOTES: readonly string[] = [
  'Très insatisfait',
  'Insatisfait',
  'Moyen',
  'Satisfait',
  'Très satisfait',
];

export const AUCUN_CHOIX = 'Pas de choix sélectionné';

/**
 * Note de 1 à 5 étoiles, utilisable avec `formControlName` / `ngModel`.
 * La valeur 0 signifie « aucune note ».
 *
 * Les étoiles sont des boutons radio natifs (masqués) : Tab pour entrer dans le groupe,
 * flèches pour changer de note, lecture correcte par les lecteurs d'écran.
 */
@Component({
  selector: 'app-star-rating',
  templateUrl: './star-rating.html',
  styleUrl: './star-rating.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  providers: [
    { provide: NG_VALUE_ACCESSOR, useExisting: forwardRef(() => StarRating), multi: true },
  ],
})
export class StarRating implements ControlValueAccessor {
  /** Question affichée au-dessus des étoiles (légende du groupe). */
  readonly question = input.required<string>();
  /** Message d'erreur affiché sous les étoiles, ou `null`. */
  readonly error = input<string | null>(null);
  readonly libelles = input<readonly string[]>(LIBELLES_NOTES);

  protected readonly name = `star-rating-${nextId++}`;
  protected readonly errorId = `${this.name}-error`;
  protected readonly etoiles = computed(() => this.libelles().map((_, i) => i + 1));

  protected readonly value = signal(0);
  protected readonly survol = signal(0);
  protected readonly disabled = signal(false);

  /** Note mise en avant : celle survolée, sinon celle choisie. */
  protected readonly affichee = computed(() => this.survol() || this.value());
  protected readonly legende = computed(() => this.libelles()[this.affichee() - 1] ?? AUCUN_CHOIX);

  private onChange: (value: number) => void = () => {};
  protected onTouched: () => void = () => {};

  protected choisir(note: number): void {
    this.value.set(note);
    this.onChange(note);
  }

  writeValue(value: number | null): void {
    this.value.set(value ?? 0);
  }

  registerOnChange(fn: (value: number) => void): void {
    this.onChange = fn;
  }

  registerOnTouched(fn: () => void): void {
    this.onTouched = fn;
  }

  setDisabledState(isDisabled: boolean): void {
    this.disabled.set(isDisabled);
  }
}
