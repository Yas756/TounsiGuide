import { Component, computed, effect, inject, input, signal, untracked, viewChild } from '@angular/core';
import { RouterLink } from '@angular/router';
import { BusinessApiService } from '../../core/business-api.service';
import { AuthService } from '../../core/auth.service';
import { BusinessPage, brandingStyle, businessErrorMessage, PAGE_ROLE_LABEL } from '../../core/business.model';
import { mediaPathSrc } from '../../core/api-media.model';
import { toUiError } from '../../core/api-error.model';
import { StarRatingComponent } from '../../shared/star-rating.component';
import { PageInfoFormComponent } from '../../shared/page-info-form.component';
import { PageWallComponent } from '../../shared/page-wall.component';
import { PageHistoryComponent } from '../../shared/page-history.component';
import { PageHeroComponent } from '../../shared/page-hero.component';
import { PageBrandingFormComponent } from '../../shared/page-branding-form.component';
import { fullDate } from '../../shared/format';
import { LocationVerificationComponent } from '../../shared/location-verification.component';

/** Kept here too: older imports of the page used it. */
export { appendWall } from '../../shared/page-wall.component';

/**
 * S3-F02 / S3-F03: a verified business page with its branding (cover banner, logo, theme colour, background,
 * tagline). Everyone sees the official information and the wall. Members of the page edit the information,
 * customize the page, hide posts from this wall only and read the history; they also get a shortcut to the
 * dashboard (/pages/:id/manage). An Admin may customize the page and read the history.
 */
@Component({
  selector: 'app-business-page-page',
  standalone: true,
  imports: [RouterLink, StarRatingComponent, PageInfoFormComponent, PageWallComponent, PageHistoryComponent,
    PageHeroComponent, PageBrandingFormComponent, LocationVerificationComponent],
  template: `
    <a class="link back" routerLink="/pages">← Toutes les pages</a>

    @if (loading()) {
      <div class="card skeleton" aria-hidden="true"><div></div><div></div><div></div></div>
      <span class="sr-only">Chargement de la page…</span>
    } @else if (notFound()) {
      <div class="card empty">
        <p><strong>Cette page n'existe pas ou n'est plus active.</strong></p>
        <a class="btn btn-primary" routerLink="/pages">Voir les pages officielles</a>
      </div>
    } @else if (loadError()) {
      <div class="banner banner-error" role="alert">
        <strong>{{ loadError() }}</strong>
        <button type="button" class="btn btn-ghost" (click)="load()">Réessayer</button>
      </div>
    } @else { @if (page(); as b) {
      <div class="branded-page" [class.branded-page-bg]="hasBackground()" [style]="pageStyle()">
        <section class="card branded-hero-card" aria-labelledby="business-title">
          <app-page-hero [data]="b">
            <div class="business-title-row">
              <h1 id="business-title">{{ b.name }}</h1>
              <span class="status status-confirmed" [title]="b.verifiedAt ? 'Vérifiée le ' + date(b.verifiedAt) : ''">Page vérifiée</span>
            </div>
            <p class="muted small">
              @if (b.location; as l) {
                {{ l.name }}@if (l.city && l.city !== l.name) { · {{ l.city }} }
              } @else { Lieu n°{{ b.locationId }} }
              <app-location-verification [locationId]="b.locationId" />
              @if (b.member && b.memberRole) { · <span class="pill pill-admin">{{ roleLabel[b.memberRole] }}</span> }
            </p>
          </app-page-hero>
          @if (b.member) {
            <div class="actions branded-hero-actions">
              <a class="btn btn-primary btn-small" [routerLink]="['/pages', b.id, 'manage']">Gérer cette page</a>
            </div>
          }
        </section>

        @if (customizing()) {
          <app-page-branding-form [page]="b" (saved)="onBrandingSaved($event)" (cancelled)="customizing.set(false)" />
        }

        <div [class.detail-layout]="b.member || auth.isAdmin()">
          <div class="detail-main">
            <section class="card business-official" aria-label="Informations officielles">
              @if (editing()) {
                <app-page-info-form [page]="b" (saved)="onInfoSaved($event)" (cancelled)="editing.set(false)" />
              } @else {
                @if (b.description) { <p class="business-description">{{ b.description }}</p> }
                <dl class="business-info">
                  @if (b.openingHours) { <div><dt>Horaires</dt><dd>{{ b.openingHours }}</dd></div> }
                  @if (b.address) { <div><dt>Adresse</dt><dd>{{ b.address }}</dd></div> }
                  @if (b.phone) { <div><dt>Téléphone</dt><dd><a class="link" [href]="'tel:' + b.phone">{{ b.phone }}</a></dd></div> }
                  @if (b.email) { <div><dt>E-mail</dt><dd><a class="link" [href]="'mailto:' + b.email">{{ b.email }}</a></dd></div> }
                  @if (b.website) { <div><dt>Site web</dt><dd><a class="link" [href]="b.website" target="_blank" rel="noopener">{{ b.website }}</a></dd></div> }
                </dl>
                @if (!hasInfo()) { <p class="muted small">Aucune information officielle pour le moment.</p> }
                @if (notice(); as n) { <div class="banner banner-info" role="status">{{ n }}</div> }
                @if (b.member || auth.isAdmin()) {
                  <div class="actions">
                    @if (b.member) {
                      <button type="button" class="btn btn-ghost" (click)="startEdit()">Modifier les informations</button>
                    }
                    @if (!customizing()) {
                      <button type="button" class="btn btn-ghost" (click)="startCustomize()">Personnaliser la page</button>
                    }
                  </div>
                }
              }
            </section>

            <app-star-rating [pageId]="b.id" />

            <app-page-wall [page]="b" (changed)="history()?.reload()" />
          </div>

          @if (b.member || auth.isAdmin()) {
            <aside class="detail-side">
              <app-page-history #history [pageId]="b.id" />
            </aside>
          }
        </div>
      </div>
    } }
  `,
  styles: [`
    .branded-page { --brand: var(--page-accent, var(--primary)); --primary-foreground: var(--page-accent-ink, #fff); }
    .branded-page .btn-primary { background: var(--page-accent, var(--brand)); color: var(--page-accent-ink, #fff); }
    .branded-page-bg { padding: 1rem; border-radius: var(--radius-lg); background-color: var(--page-bg, var(--bg));
      background-size: cover; background-position: center; background-attachment: local; }
    /* Text outside the cards sits on a readable panel when the page has a background. */
    .branded-page-bg ::ng-deep .section-heading { background: color-mix(in srgb, var(--surface-raised) 92%, transparent);
      padding: .7rem .9rem; border-radius: var(--radius-md); }
    .branded-hero-card { padding: 0 0 1rem; overflow: hidden; }
    .branded-hero-card .business-title-row { display: flex; align-items: center; gap: .6rem; flex-wrap: wrap; }
    .branded-hero-actions { padding: 0 1.1rem; justify-content: flex-end; }
  `],
})
export class BusinessPagePage {
  private readonly api = inject(BusinessApiService);
  readonly auth = inject(AuthService);
  readonly history = viewChild<PageHistoryComponent>('history');

  /** Route parameter :id (withComponentInputBinding). */
  readonly id = input.required<string>();

  readonly roleLabel = PAGE_ROLE_LABEL;

  readonly page = signal<BusinessPage | null>(null);
  readonly loading = signal(true);
  readonly notFound = signal(false);
  readonly loadError = signal<string | null>(null);
  readonly editing = signal(false);
  readonly customizing = signal(false);
  readonly notice = signal<string | null>(null);

  readonly hasInfo = computed(() => {
    const b = this.page();
    return !!b && !!(b.description || b.openingHours || b.address || b.phone || b.email || b.website);
  });
  readonly hasBackground = computed(() => !!(this.page()?.backgroundUrl || this.page()?.backgroundColor));
  readonly pageStyle = computed(() => {
    const b = this.page();
    if (!b) return {};
    const style: Record<string, string> = brandingStyle(b);
    const bg = mediaPathSrc(b.backgroundUrl);
    if (bg) style['background-image'] = `url("${bg}")`;
    return style;
  });

  constructor() {
    effect(() => {
      this.id();
      untracked(() => this.load());
    });
  }

  load(): void {
    this.loading.set(true);
    this.notFound.set(false);
    this.loadError.set(null);
    this.editing.set(false);
    this.customizing.set(false);
    const id = Number(this.id());
    if (!Number.isInteger(id) || id <= 0) {
      this.notFound.set(true);
      this.loading.set(false);
      return;
    }
    this.api.get(id).subscribe({
      next: page => {
        this.page.set(page);
        this.loading.set(false);
      },
      error: err => {
        const error = toUiError(err);
        if ((error.status === 404 && error.code !== 'HTTP_404') || error.status === 400) this.notFound.set(true);
        else this.loadError.set(businessErrorMessage(error));
        this.loading.set(false);
      },
    });
  }

  startEdit(): void {
    this.notice.set(null);
    this.editing.set(true);
  }

  startCustomize(): void {
    this.notice.set(null);
    this.customizing.set(true);
  }

  onInfoSaved(updated: BusinessPage): void {
    this.page.set(updated);
    this.editing.set(false);
    this.notice.set('Informations officielles enregistrées.');
    this.history()?.reload();
  }

  onBrandingSaved(updated: BusinessPage): void {
    this.page.set(updated);
    this.customizing.set(false);
    this.notice.set('Image de marque enregistrée.');
  }

  date(iso: string | null): string {
    return iso ? fullDate(iso) : '';
  }
}
