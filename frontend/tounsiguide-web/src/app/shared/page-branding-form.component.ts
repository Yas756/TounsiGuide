import { Component, computed, effect, inject, input, output, signal, untracked } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiMedia, mediaPathSrc } from '../core/api-media.model';
import { BusinessApiService } from '../core/business-api.service';
import {
  BusinessPage,
  businessErrorMessage,
  mediaIdOf,
  readableTextColor,
  TAGLINE_MAX_LENGTH,
  UpdateBrandingRequest,
  validateBranding,
} from '../core/business.model';
import { toUiError } from '../core/api-error.model';
import { ImageUploadComponent } from './image-upload.component';
import { PageHeroComponent, PageHeroData } from './page-hero.component';

/** The form state: what will be sent, plus the paths to preview (a fresh upload is previewed by its path too). */
interface BrandingForm extends UpdateBrandingRequest {
  logoUrl: string | null;
  coverUrl: string | null;
  backgroundUrl: string | null;
}

export function brandingFormOf(page: BusinessPage): BrandingForm {
  return {
    logoMediaId: mediaIdOf(page.logoUrl),
    coverMediaId: mediaIdOf(page.coverUrl),
    backgroundMediaId: mediaIdOf(page.backgroundUrl),
    themeColor: page.themeColor ?? null,
    backgroundColor: page.backgroundColor ?? null,
    tagline: page.tagline ?? '',
    logoUrl: page.logoUrl ?? null,
    coverUrl: page.coverUrl ?? null,
    backgroundUrl: page.backgroundUrl ?? null,
  };
}

/** The request body: trimmed tagline, blanks as null. */
export function toBrandingRequest(form: UpdateBrandingRequest): UpdateBrandingRequest {
  return {
    logoMediaId: form.logoMediaId || null,
    coverMediaId: form.coverMediaId || null,
    backgroundMediaId: form.backgroundMediaId || null,
    themeColor: form.themeColor || null,
    backgroundColor: form.backgroundColor || null,
    tagline: (form.tagline ?? '').trim() || null,
  };
}

type ImageSlot = 'logo' | 'cover' | 'background';

/**
 * « Personnaliser la page »: logo, cover banner, background image, theme and background colours and a tagline,
 * with a live preview. Page members and administrators. Images are uploaded with the PAGE_* purposes, then saved
 * all together with PUT /business-pages/{id}/branding.
 */
@Component({
  selector: 'app-page-branding-form',
  standalone: true,
  imports: [FormsModule, ImageUploadComponent, PageHeroComponent],
  template: `
    <form class="card branding-form" (ngSubmit)="save()" novalidate aria-labelledby="branding-title">
      <h2 id="branding-title">Personnaliser la page</h2>
      <p class="muted small">Donnez à votre page les couleurs de votre établissement. Les changements ne sont visibles qu'après « Enregistrer ».</p>

      <div class="branding-preview" aria-label="Aperçu">
        <span class="card-kicker">Aperçu</span>
        <div class="branding-preview-frame" [style.background-color]="form().backgroundColor || null"
             [style.background-image]="previewBackground()">
          <app-page-hero [data]="preview()" [compact]="true">
            <strong class="branding-preview-name">{{ page().name }}</strong>
          </app-page-hero>
          <div class="branding-preview-card">
            <span class="branding-preview-button" [style.background]="form().themeColor || null"
                  [style.color]="form().themeColor ? ink(form().themeColor) : null">Bouton de la page</span>
          </div>
        </div>
      </div>

      <div class="branding-grid">
        <div class="field">
          <span class="label">Logo</span>
          <app-image-upload purpose="PAGE_LOGO" shape="round" chooseText="Choisir un logo" emptyText="Initiales"
                            [currentUrl]="page().logoUrl" [disabled]="saving()"
                            (uploaded)="setImage('logo', $event)" (removed)="clearImage('logo')" />
        </div>
        <div class="field branding-wide">
          <span class="label">Bannière</span>
          <app-image-upload purpose="PAGE_COVER" shape="wide" chooseText="Choisir une bannière" emptyText="Dégradé de la couleur du thème"
                            [currentUrl]="page().coverUrl" [disabled]="saving()"
                            (uploaded)="setImage('cover', $event)" (removed)="clearImage('cover')" />
        </div>
        <div class="field branding-wide">
          <span class="label">Arrière-plan</span>
          <app-image-upload purpose="PAGE_BACKGROUND" shape="wide" chooseText="Choisir un arrière-plan" emptyText="Aucun arrière-plan"
                            [currentUrl]="page().backgroundUrl" [disabled]="saving()"
                            (uploaded)="setImage('background', $event)" (removed)="clearImage('background')" />
          <span class="hint muted small">Les cartes de la page restent sur fond clair pour rester lisibles.</span>
        </div>
      </div>

      <div class="location-form-row">
        <div class="field">
          <label class="label" for="theme-color">Couleur du thème</label>
          <div class="color-row">
            <input id="theme-color" type="color" name="themeColorPicker" [ngModel]="form().themeColor || '#bd0f2b'"
                   (ngModelChange)="set('themeColor', $event)" [disabled]="saving()" />
            <input type="text" name="themeColor" class="color-text" maxlength="7" placeholder="Par défaut"
                   [ngModel]="form().themeColor ?? ''" (ngModelChange)="set('themeColor', $event)"
                   [attr.aria-invalid]="!!errors()['themeColor']" aria-label="Couleur du thème (#RRGGBB)" />
            @if (form().themeColor) { <button type="button" class="btn btn-ghost btn-small" (click)="set('themeColor', '')">Par défaut</button> }
          </div>
          @if (errors()['themeColor']; as m) { <span class="field-error">{{ m }}</span> }
        </div>
        <div class="field">
          <label class="label" for="background-color">Couleur de fond</label>
          <div class="color-row">
            <input id="background-color" type="color" name="backgroundColorPicker" [ngModel]="form().backgroundColor || '#faf9f7'"
                   (ngModelChange)="set('backgroundColor', $event)" [disabled]="saving()" />
            <input type="text" name="backgroundColor" class="color-text" maxlength="7" placeholder="Par défaut"
                   [ngModel]="form().backgroundColor ?? ''" (ngModelChange)="set('backgroundColor', $event)"
                   [attr.aria-invalid]="!!errors()['backgroundColor']" aria-label="Couleur de fond (#RRGGBB)" />
            @if (form().backgroundColor) { <button type="button" class="btn btn-ghost btn-small" (click)="set('backgroundColor', '')">Par défaut</button> }
          </div>
          @if (errors()['backgroundColor']; as m) { <span class="field-error">{{ m }}</span> }
        </div>
      </div>

      <label class="field">
        <span class="label">Slogan</span>
        <input name="tagline" [ngModel]="form().tagline" (ngModelChange)="set('tagline', $event)" [maxlength]="taglineMax"
               placeholder="Ex. : Le meilleur thé à la menthe de Sidi Bou Saïd" [attr.aria-invalid]="!!errors()['tagline']" />
        <span class="hint char-count" [class.near-limit]="taglineLength() > taglineMax - 20">{{ taglineLength() }} / {{ taglineMax }}</span>
        @if (errors()['tagline']; as m) { <span class="field-error">{{ m }}</span> }
      </label>

      @if (saveError(); as m) { <div class="banner banner-error" role="alert">{{ m }}</div> }
      <div class="actions">
        <button type="button" class="btn btn-ghost" (click)="cancel()" [disabled]="saving()">Annuler</button>
        <button type="submit" class="btn btn-primary" [disabled]="saving()">{{ saving() ? 'Enregistrement…' : 'Enregistrer' }}</button>
      </div>
    </form>
  `,
  styles: [`
    .branding-form { display: grid; gap: .9rem; }
    .branding-preview { display: grid; gap: .35rem; }
    .branding-preview-frame { border: 1px solid var(--line); border-radius: var(--radius-md); padding: .6rem; background-size: cover; background-position: center; }
    .branding-preview-name { font-size: 1.1rem; }
    .branding-preview-card { margin-top: .6rem; padding: .7rem; border-radius: var(--radius-sm); background: var(--surface-raised); border: 1px solid var(--line); }
    .branding-preview-button { display: inline-block; padding: .4rem .8rem; border-radius: 999px; background: var(--brand); color: var(--primary-foreground); font-weight: 700; font-size: .85rem; }
    .branding-grid { display: grid; grid-template-columns: auto minmax(0, 1fr); gap: 1rem; align-items: start; }
    .branding-wide { grid-column: 2; }
    .branding-grid > .field:first-child { grid-row: span 2; }
    .color-row { display: flex; align-items: center; gap: .45rem; flex-wrap: wrap; }
    .color-row input[type=color] { width: 44px; height: 38px; padding: 2px; border: 1px solid var(--line); border-radius: 8px; background: var(--surface); cursor: pointer; }
    .color-text { width: 8.5rem; font-family: ui-monospace, monospace; }
    @media (max-width: 640px) { .branding-grid { grid-template-columns: 1fr; } .branding-wide { grid-column: auto; } .branding-grid > .field:first-child { grid-row: auto; } }
  `],
})
export class PageBrandingFormComponent {
  private readonly api = inject(BusinessApiService);

  readonly page = input.required<BusinessPage>();
  readonly saved = output<BusinessPage>();
  readonly cancelled = output<void>();

  readonly taglineMax = TAGLINE_MAX_LENGTH;
  readonly ink = readableTextColor;
  readonly form = signal<BrandingForm>(brandingFormOf({} as BusinessPage));
  readonly errors = signal<Record<string, string>>({});
  readonly saving = signal(false);
  readonly saveError = signal<string | null>(null);

  readonly taglineLength = computed(() => (this.form().tagline ?? '').length);
  readonly preview = computed<PageHeroData>(() => {
    const f = this.form();
    return {
      name: this.page().name,
      logoUrl: f.logoUrl,
      coverUrl: f.coverUrl,
      themeColor: f.themeColor,
      backgroundColor: f.backgroundColor,
      tagline: (f.tagline ?? '').trim() || null,
    };
  });
  readonly previewBackground = computed(() => {
    const url = mediaPathSrc(this.form().backgroundUrl);
    return url ? `url("${url}")` : null;
  });

  constructor() {
    effect(() => {
      const page = this.page();
      untracked(() => {
        this.form.set(brandingFormOf(page));
        this.errors.set({});
        this.saveError.set(null);
      });
    }, { allowSignalWrites: true });
  }

  set(field: 'themeColor' | 'backgroundColor' | 'tagline', value: string): void {
    const clean = field === 'tagline' ? value ?? '' : (value ?? '').trim();
    this.form.update(f => ({ ...f, [field]: field === 'tagline' ? clean : clean || null }));
    this.errors.set(validateBranding(this.form()));
  }

  setImage(slot: ImageSlot, media: ApiMedia): void {
    this.form.update(f => ({ ...f, [`${slot}MediaId`]: media.id, [`${slot}Url`]: media.url }));
  }

  clearImage(slot: ImageSlot): void {
    this.form.update(f => ({ ...f, [`${slot}MediaId`]: null, [`${slot}Url`]: null }));
  }

  cancel(): void {
    this.form.set(brandingFormOf(this.page()));
    this.cancelled.emit();
  }

  save(): void {
    if (this.saving()) return;
    const errors = validateBranding(this.form());
    this.errors.set(errors);
    this.saveError.set(null);
    if (Object.keys(errors).length) return;
    this.saving.set(true);
    this.api.updateBranding(this.page().id, toBrandingRequest(this.form())).subscribe({
      next: updated => {
        this.saving.set(false);
        this.saved.emit(updated);
      },
      error: err => {
        this.saving.set(false);
        const error = toUiError(err);
        if (error.code === 'VALIDATION_ERROR' && Object.keys(error.details).length) this.errors.set(error.details);
        this.saveError.set(
          error.status === 403
            ? 'Seuls les représentants de la page et les administrateurs peuvent la personnaliser.'
            : businessErrorMessage(error),
        );
      },
    });
  }

}
