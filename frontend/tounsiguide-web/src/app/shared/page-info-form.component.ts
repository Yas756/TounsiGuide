import { Component, effect, inject, input, output, signal, untracked } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { BusinessApiService } from '../core/business-api.service';
import {
  BusinessPage,
  businessErrorMessage,
  PAGE_FIELD_LIMITS,
  toUpdateRequest,
  UpdatePageRequest,
  validatePageForm,
} from '../core/business.model';
import { toUiError } from '../core/api-error.model';

export function formOf(page: BusinessPage): UpdatePageRequest {
  return {
    name: page.name,
    description: page.description ?? '',
    openingHours: page.openingHours ?? '',
    phone: page.phone ?? '',
    email: page.email ?? '',
    website: page.website ?? '',
    address: page.address ?? '',
  };
}

/**
 * Edit form of the official information of a page (S3-US04): used on the page itself and in the « Informations »
 * tab of the representative dashboard. Emits the saved page.
 */
@Component({
  selector: 'app-page-info-form',
  standalone: true,
  imports: [FormsModule],
  template: `
    <form class="business-edit" (ngSubmit)="save()" novalidate>
      <h2>Modifier les informations officielles</h2>
      <label class="field">
        <span class="label">Nom *</span>
        <input name="name" [maxlength]="limits.name" [ngModel]="form().name" (ngModelChange)="set('name', $event)"
               [attr.aria-invalid]="!!errors()['name']" />
        @if (errors()['name']; as m) { <span class="field-error">{{ m }}</span> }
      </label>
      <label class="field">
        <span class="label">Description</span>
        <textarea name="description" rows="4" [ngModel]="form().description" (ngModelChange)="set('description', $event)"></textarea>
        <span class="hint char-count" [class.near-limit]="(form().description ?? '').length > limits.description - 100">
          {{ (form().description ?? '').length }} / {{ limits.description }}
        </span>
        @if (errors()['description']; as m) { <span class="field-error">{{ m }}</span> }
      </label>
      <label class="field">
        <span class="label">Horaires</span>
        <textarea name="openingHours" rows="2" [maxlength]="limits.openingHours" [ngModel]="form().openingHours"
                  (ngModelChange)="set('openingHours', $event)" placeholder="Ex. : tous les jours, 8h–23h"></textarea>
        @if (errors()['openingHours']; as m) { <span class="field-error">{{ m }}</span> }
      </label>
      <div class="location-form-row">
        <label class="field">
          <span class="label">Téléphone</span>
          <input name="phone" type="tel" [maxlength]="limits.phone" [ngModel]="form().phone" (ngModelChange)="set('phone', $event)"
                 [attr.aria-invalid]="!!errors()['phone']" />
          @if (errors()['phone']; as m) { <span class="field-error">{{ m }}</span> }
        </label>
        <label class="field">
          <span class="label">E-mail</span>
          <input name="email" type="email" [maxlength]="limits.email" [ngModel]="form().email" (ngModelChange)="set('email', $event)"
                 [attr.aria-invalid]="!!errors()['email']" />
          @if (errors()['email']; as m) { <span class="field-error">{{ m }}</span> }
        </label>
      </div>
      <label class="field">
        <span class="label">Site web</span>
        <input name="website" type="url" [maxlength]="limits.website" [ngModel]="form().website" (ngModelChange)="set('website', $event)"
               placeholder="https://…" [attr.aria-invalid]="!!errors()['website']" />
        @if (errors()['website']; as m) { <span class="field-error">{{ m }}</span> }
      </label>
      <label class="field">
        <span class="label">Adresse</span>
        <input name="address" [maxlength]="limits.address" [ngModel]="form().address" (ngModelChange)="set('address', $event)" />
        @if (errors()['address']; as m) { <span class="field-error">{{ m }}</span> }
      </label>
      @if (saveError(); as m) { <div class="banner banner-error" role="alert">{{ m }}</div> }
      <div class="actions">
        @if (cancellable()) {
          <button type="button" class="btn btn-ghost" (click)="cancelled.emit()" [disabled]="saving()">Annuler</button>
        }
        <button type="submit" class="btn btn-primary" [disabled]="saving()">{{ saving() ? 'Enregistrement…' : 'Enregistrer' }}</button>
      </div>
    </form>
  `,
})
export class PageInfoFormComponent {
  private readonly api = inject(BusinessApiService);

  readonly page = input.required<BusinessPage>();
  readonly cancellable = input(true);
  readonly saved = output<BusinessPage>();
  readonly cancelled = output<void>();

  readonly limits = PAGE_FIELD_LIMITS;
  readonly form = signal<UpdatePageRequest>({ name: '', description: '', openingHours: '', phone: '', email: '', website: '', address: '' });
  readonly errors = signal<Record<string, string>>({});
  readonly saving = signal(false);
  readonly saveError = signal<string | null>(null);

  constructor() {
    effect(() => {
      const page = this.page();
      untracked(() => {
        this.form.set(formOf(page));
        this.errors.set({});
        this.saveError.set(null);
      });
    }, { allowSignalWrites: true });
  }

  set(field: keyof UpdatePageRequest, value: string): void {
    this.form.update(f => ({ ...f, [field]: value ?? '' }));
  }

  save(): void {
    if (this.saving()) return;
    const errors = validatePageForm(this.form());
    this.errors.set(errors);
    this.saveError.set(null);
    if (Object.keys(errors).length) return;
    this.saving.set(true);
    this.api.update(this.page().id, toUpdateRequest(this.form())).subscribe({
      next: updated => {
        this.saving.set(false);
        this.saved.emit(updated);
      },
      error: err => {
        this.saving.set(false);
        const error = toUiError(err);
        if (error.code === 'VALIDATION_ERROR' && Object.keys(error.details).length) this.errors.set(error.details);
        this.saveError.set(
          error.status === 403 ? 'Seuls les représentants de la page peuvent modifier ses informations.' : businessErrorMessage(error),
        );
      },
    });
  }
}
