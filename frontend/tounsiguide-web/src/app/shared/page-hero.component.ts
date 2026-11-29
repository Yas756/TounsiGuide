import { Component, computed, input } from '@angular/core';
import { mediaPathSrc } from '../core/api-media.model';
import { brandingStyle } from '../core/business.model';
import { AvatarComponent } from './avatar.component';

/** What the hero needs: the page name and its branding (a saved page or the live preview of the form). */
export interface PageHeroData {
  name: string;
  logoUrl?: string | null;
  coverUrl?: string | null;
  themeColor?: string | null;
  backgroundColor?: string | null;
  tagline?: string | null;
}

/**
 * Top of an official page: the cover banner (or a gradient in the theme colour), the logo overlapping it (initials
 * of the page name without logo) and, projected, the title row. Used by the page and by the branding preview.
 */
@Component({
  selector: 'app-page-hero',
  standalone: true,
  imports: [AvatarComponent],
  template: `
    <div class="page-hero" [class.page-hero-compact]="compact()" [style]="vars()">
      <div class="page-hero-cover">
        @if (cover(); as c) { <img [src]="c" alt="" /> }
      </div>
      <div class="page-hero-body">
        <div class="page-hero-logo">
          <app-avatar [name]="data().name || '?'" [src]="data().logoUrl" [size]="compact() ? 'lg' : 'xl'" />
        </div>
        <div class="page-hero-text">
          <ng-content />
          @if (data().tagline) { <p class="page-hero-tagline">{{ data().tagline }}</p> }
        </div>
      </div>
    </div>
  `,
  styles: [`
    :host { display: block; }
    .page-hero { --hero-accent: var(--page-accent, var(--brand)); position: relative; margin-bottom: .25rem; }
    .page-hero-cover { height: clamp(120px, 22vw, 220px); border-radius: var(--radius-lg) var(--radius-lg) 0 0; overflow: hidden;
      background: linear-gradient(135deg, var(--hero-accent), color-mix(in srgb, var(--hero-accent) 55%, #000)); }
    .page-hero-compact .page-hero-cover { height: 90px; border-radius: var(--radius-md) var(--radius-md) 0 0; }
    .page-hero-cover img { width: 100%; height: 100%; object-fit: cover; display: block; }
    .page-hero-body { display: flex; align-items: flex-end; gap: 1rem; padding: 0 1.1rem; margin-top: -48px; }
    .page-hero-compact .page-hero-body { margin-top: -28px; padding: 0 .8rem; gap: .7rem; }
    .page-hero-logo { flex: none; border-radius: 50%; padding: 4px; background: var(--surface-raised); box-shadow: var(--shadow-md);
      outline: 3px solid var(--hero-accent); outline-offset: -3px; }
    .page-hero-logo ::ng-deep .avatar { background: var(--surface); }
    .page-hero-text { min-width: 0; padding-bottom: .2rem; padding-top: 52px; }
    .page-hero-compact .page-hero-text { padding-top: 32px; }
    .page-hero-tagline { margin: .15rem 0 0; font-size: 1.02rem; color: var(--muted); font-style: italic; overflow-wrap: anywhere; }
    @media (max-width: 560px) { .page-hero-body { flex-direction: column; align-items: flex-start; } .page-hero-text { padding-top: 0; } }
  `],
})
export class PageHeroComponent {
  readonly data = input.required<PageHeroData>();
  readonly compact = input(false);

  readonly cover = computed(() => mediaPathSrc(this.data().coverUrl));
  readonly vars = computed(() => brandingStyle(this.data()));
}
