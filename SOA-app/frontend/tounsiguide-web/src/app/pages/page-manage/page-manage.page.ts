import { Component, computed, effect, inject, input, signal, untracked } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { BusinessApiService } from '../../core/business-api.service';
import { AuthService } from '../../core/auth.service';
import { BusinessPage, businessErrorMessage, PAGE_ROLE_LABEL, PageStats } from '../../core/business.model';
import { toUiError } from '../../core/api-error.model';
import { AvatarComponent } from '../../shared/avatar.component';
import { MANAGE_TABS, ManageTab } from '../../shared/my-page-card.component';
import { PageInfoFormComponent } from '../../shared/page-info-form.component';
import { PageBrandingFormComponent } from '../../shared/page-branding-form.component';
import { PageWallComponent } from '../../shared/page-wall.component';
import { PageHistoryComponent } from '../../shared/page-history.component';
import { fullDate, relativeTime } from '../../shared/format';

/** The tab from ?tab=, « Aperçu » when absent or unknown. */
export function manageTabOf(value: string | null | undefined): ManageTab {
  return MANAGE_TABS.some(t => t.id === value) ? (value as ManageTab) : 'apercu';
}

/**
 * Dashboard of one page (/pages/:id/manage?tab=…) for its members and Admin; anyone else is sent to /forbidden.
 * Tabs: Aperçu (key figures), Informations (official information), Image de marque (branding), Publications (the
 * wall with the hidden posts, hide/unhide) and Historique (every action on the page).
 */
@Component({
  selector: 'app-page-manage-page',
  standalone: true,
  imports: [RouterLink, AvatarComponent, PageInfoFormComponent, PageBrandingFormComponent, PageWallComponent, PageHistoryComponent],
  template: `
    <a class="link back" routerLink="/my-pages">← Tableau de bord représentant</a>

    @if (loading()) {
      <div class="card skeleton" aria-hidden="true"><div></div><div></div><div></div></div>
    } @else if (error()) {
      <div class="banner banner-error" role="alert">
        <strong>{{ error() }}</strong>
        <button type="button" class="btn btn-ghost" (click)="load()">Réessayer</button>
      </div>
    } @else { @if (page(); as b) {
      <header class="manage-head">
        <app-avatar [name]="b.name" [src]="b.logoUrl" size="lg" />
        <div class="manage-title">
          <p class="eyebrow">Gérer la page</p>
          <h1>{{ b.name }}</h1>
          <span class="muted small">
            @if (b.memberRole; as r) { <span class="pill pill-admin">{{ roleLabel[r] }}</span> }
            @else if (auth.isAdmin()) { <span class="pill pill-admin">Admin</span> }
          </span>
        </div>
        <a class="btn btn-ghost" [routerLink]="['/pages', b.id]">Voir la page</a>
      </header>

      <nav class="manage-tabs" role="tablist" aria-label="Sections de la page">
        @for (t of tabs; track t.id) {
          <a role="tab" class="manage-tab" [class.active]="current() === t.id" [attr.aria-selected]="current() === t.id"
             [routerLink]="[]" [queryParams]="{ tab: t.id === 'apercu' ? null : t.id }" queryParamsHandling="merge">{{ t.label }}</a>
        }
      </nav>

      @if (notice(); as n) { <div class="banner banner-info" role="status">{{ n }}</div> }

      @switch (current()) {
        @case ('apercu') {
          @if (statsError(); as m) { <p class="banner banner-error" role="alert">{{ m }}</p> }
          @if (stats(); as s) {
            <section class="manage-stats" aria-label="Chiffres clés">
              <div class="card manage-stat"><span class="muted small">Note moyenne</span><strong>{{ s.ratingAverage !== null ? s.ratingAverage.toFixed(1).replace('.', ',') + ' / 5' : '—' }}</strong><small class="muted">{{ s.ratingCount }} note{{ s.ratingCount > 1 ? 's' : '' }}</small></div>
              <div class="card manage-stat"><span class="muted small">Publications sur le mur</span><strong>{{ s.wallPostCount ?? '—' }}</strong>@if (s.wallPostCount === null) { <small class="muted">Service des lieux indisponible</small> }</div>
              <div class="card manage-stat"><span class="muted small">Publications masquées</span><strong>{{ s.hiddenPostCount }}</strong></div>
              <div class="card manage-stat"><span class="muted small">Dernière mise à jour</span><strong>{{ s.lastUpdatedAt ? ago(s.lastUpdatedAt) : '—' }}</strong><small class="muted">{{ s.lastUpdatedAt ? date(s.lastUpdatedAt) : '' }}</small></div>
            </section>
            @if (s.ratingCount) {
              <section class="card" aria-label="Répartition des notes">
                <h2>Répartition des notes</h2>
                @for (n of [5, 4, 3, 2, 1]; track n) {
                  <div class="manage-bar small"><span>{{ n }} ★</span><span class="manage-bar-track"><span [style.width.%]="percent(s, n)"></span></span><span>{{ s.ratingDistribution[n - 1] }}</span></div>
                }
              </section>
            }
          } @else if (!statsError()) {
            <div class="card skeleton" aria-hidden="true"><div></div><div></div></div>
          }
          <section class="manage-shortcuts" aria-label="Raccourcis">
            <a class="btn btn-ghost" [routerLink]="[]" [queryParams]="{ tab: 'informations' }">Modifier les informations</a>
            <a class="btn btn-ghost" [routerLink]="[]" [queryParams]="{ tab: 'marque' }">Personnaliser la page</a>
            <a class="btn btn-ghost" [routerLink]="[]" [queryParams]="{ tab: 'publications' }">Gérer les publications</a>
          </section>
        }
        @case ('informations') {
          @if (b.member) {
            <section class="card"><app-page-info-form [page]="b" [cancellable]="false" (saved)="onSaved($event, 'Informations officielles enregistrées.')" /></section>
          } @else {
            <p class="card muted">Les informations officielles appartiennent à l'établissement : seuls les représentants de la page peuvent les modifier.</p>
          }
        }
        @case ('marque') {
          <app-page-branding-form [page]="b" (saved)="onSaved($event, 'Image de marque enregistrée.')" (cancelled)="notice.set(null)" />
        }
        @case ('publications') {
          <app-page-wall [page]="b" [startWithHidden]="true" title="Publications associées" (changed)="loadStats()" />
        }
        @case ('historique') {
          <app-page-history [pageId]="b.id" [all]="true" title="Historique de la page" />
        }
      }
    } }
  `,
  styles: [`
    .manage-head { display: flex; align-items: center; gap: 1rem; flex-wrap: wrap; margin-bottom: 1rem; }
    .manage-title { flex: 1; min-width: 0; }
    .manage-title h1 { overflow-wrap: anywhere; }
    .manage-tabs { display: flex; gap: .25rem; flex-wrap: wrap; border-bottom: 1px solid var(--line); margin-bottom: 1rem; }
    .manage-tab { padding: .55rem .85rem; text-decoration: none; color: var(--muted); border-bottom: 3px solid transparent; font-weight: 600; font-size: .92rem; }
    .manage-tab.active { color: var(--brand-ink); border-bottom-color: var(--brand); }
    .manage-stats { display: grid; grid-template-columns: repeat(auto-fit, minmax(170px, 1fr)); gap: .75rem; }
    .manage-stat { display: grid; gap: .2rem; margin: 0; }
    .manage-stat strong { font-size: 1.5rem; }
    .manage-bar { display: grid; grid-template-columns: 2.5rem 1fr 2rem; align-items: center; gap: .5rem; margin: .3rem 0; }
    .manage-bar-track { height: 8px; border-radius: 999px; background: var(--muted-surface); overflow: hidden; }
    .manage-bar-track span { display: block; height: 100%; background: #e0a106; }
    .manage-shortcuts { display: flex; flex-wrap: wrap; gap: .5rem; margin-top: 1rem; }
  `],
})
export class PageManagePage {
  private readonly api = inject(BusinessApiService);
  private readonly router = inject(Router);
  readonly auth = inject(AuthService);

  /** Route parameter :id and query parameter ?tab= (withComponentInputBinding). */
  readonly id = input.required<string>();
  readonly tab = input<string | undefined>();

  readonly tabs = MANAGE_TABS;
  readonly roleLabel = PAGE_ROLE_LABEL;
  readonly ago = relativeTime;
  readonly current = computed(() => manageTabOf(this.tab()));

  readonly page = signal<BusinessPage | null>(null);
  readonly stats = signal<PageStats | null>(null);
  readonly statsError = signal<string | null>(null);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly notice = signal<string | null>(null);

  constructor() {
    effect(() => {
      this.id();
      untracked(() => this.load());
    });
  }

  load(): void {
    const id = Number(this.id());
    this.loading.set(true);
    this.error.set(null);
    if (!Number.isInteger(id) || id <= 0) {
      this.router.navigateByUrl('/not-found-page', { skipLocationChange: true });
      return;
    }
    this.api.get(id).subscribe({
      next: page => {
        if (!page.member && !this.auth.isAdmin()) {
          this.router.navigate(['/forbidden']);
          return;
        }
        this.page.set(page);
        this.loading.set(false);
        this.loadStats();
      },
      error: err => {
        this.error.set(businessErrorMessage(toUiError(err)));
        this.loading.set(false);
      },
    });
  }

  loadStats(): void {
    const b = this.page();
    if (!b) return;
    this.statsError.set(null);
    this.api.stats(b.id).subscribe({
      next: s => this.stats.set(s),
      error: err => this.statsError.set(businessErrorMessage(toUiError(err))),
    });
  }

  onSaved(updated: BusinessPage, message: string): void {
    this.page.set(updated);
    this.notice.set(message);
    this.loadStats();
  }

  percent(s: PageStats, stars: number): number {
    return s.ratingCount ? Math.round((100 * (s.ratingDistribution[stars - 1] ?? 0)) / s.ratingCount) : 0;
  }

  date(iso: string): string {
    return fullDate(iso);
  }
}
