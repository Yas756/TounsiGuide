import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { BusinessPage, PAGE_ROLE_LABEL, PageStats } from '../core/business.model';
import { AvatarComponent } from './avatar.component';

/** Tabs of /pages/:id/manage (deep links with ?tab=). */
export type ManageTab = 'apercu' | 'informations' | 'marque' | 'publications' | 'historique';
export const MANAGE_TABS: { id: ManageTab; label: string }[] = [
  { id: 'apercu', label: 'Aperçu' },
  { id: 'informations', label: 'Informations' },
  { id: 'marque', label: 'Image de marque' },
  { id: 'publications', label: 'Publications' },
  { id: 'historique', label: 'Historique' },
];

/**
 * One page of a representative with its direct shortcuts (one click each): view the page, open the dashboard,
 * edit the information, customize the page, see the associated posts. Optional key figures.
 */
@Component({
  selector: 'app-my-page-card',
  standalone: true,
  imports: [RouterLink, AvatarComponent],
  template: `
    <article class="card my-page-card">
      <header class="my-page-head">
        <app-avatar [name]="page().name" [src]="page().logoUrl" size="lg" />
        <div class="my-page-title">
          <a class="my-page-name" [routerLink]="['/pages', page().id]">{{ page().name }}</a>
          <span class="muted small">
            @if (page().memberRole; as r) { <span class="pill pill-admin">{{ roleLabel[r] }}</span> }
            @if (page().location; as l) { {{ l.city || l.name }} }
          </span>
        </div>
      </header>
      @if (stats(); as s) {
        <dl class="my-page-stats">
          <div><dt>Note</dt><dd>{{ s.ratingAverage !== null ? s.ratingAverage.toFixed(1).replace('.', ',') + ' ★' : '—' }} <small class="muted">({{ s.ratingCount }})</small></dd></div>
          <div><dt>Publications</dt><dd>{{ s.wallPostCount ?? '—' }}</dd></div>
          <div><dt>Masquées</dt><dd>{{ s.hiddenPostCount }}</dd></div>
        </dl>
      }
      <nav class="my-page-actions" [attr.aria-label]="'Raccourcis pour ' + page().name">
        <a class="btn btn-ghost btn-small" [routerLink]="['/pages', page().id]">Voir la page</a>
        <a class="btn btn-primary btn-small" [routerLink]="['/pages', page().id, 'manage']">Gérer</a>
        <a class="btn btn-ghost btn-small" [routerLink]="['/pages', page().id, 'manage']" [queryParams]="{ tab: 'informations' }">Modifier les informations</a>
        <a class="btn btn-ghost btn-small" [routerLink]="['/pages', page().id, 'manage']" [queryParams]="{ tab: 'marque' }">Personnaliser</a>
        <a class="btn btn-ghost btn-small" [routerLink]="['/pages', page().id, 'manage']" [queryParams]="{ tab: 'publications' }">Publications associées</a>
      </nav>
    </article>
  `,
  styles: [`
    .my-page-card { display: grid; gap: .75rem; }
    .my-page-head { display: flex; align-items: center; gap: .75rem; }
    .my-page-title { display: grid; gap: .15rem; min-width: 0; }
    .my-page-name { font-weight: 700; font-size: 1.05rem; color: inherit; text-decoration: none; overflow-wrap: anywhere; }
    .my-page-name:hover { text-decoration: underline; }
    .my-page-stats { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: .5rem; margin: 0; }
    .my-page-stats div { padding: .45rem .6rem; border-radius: var(--radius-sm); background: var(--muted-surface); }
    .my-page-stats dt { font-size: .75rem; color: var(--muted); }
    .my-page-stats dd { margin: 0; font-weight: 700; }
    .my-page-actions { display: flex; flex-wrap: wrap; gap: .4rem; }
  `],
})
export class MyPageCardComponent {
  readonly page = input.required<BusinessPage>();
  readonly stats = input<PageStats | null>(null);
  readonly roleLabel = PAGE_ROLE_LABEL;
}
