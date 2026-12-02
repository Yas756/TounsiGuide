import { Component, effect, inject, input, output, signal, untracked } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { BUSINESS_PAGE_SIZE, BusinessApiService } from '../core/business-api.service';
import { BusinessPage, businessErrorMessage, HIDE_REASON_MAX_LENGTH, WallPost } from '../core/business.model';
import { toUiError } from '../core/api-error.model';
import { AvatarComponent } from './avatar.component';
import { MediaGalleryComponent } from './media-gallery.component';
import { fullDate, relativeTime, wasEdited } from './format';

/** Appends the wall posts not already shown (a hide/unhide between two pages can shift them by one). */
export function appendWall(shown: WallPost[], incoming: WallPost[]): WallPost[] {
  const ids = new Set(shown.map(p => p.id));
  return [...shown, ...incoming.filter(p => !ids.has(p.id))];
}

/**
 * S3-F03: the wall of a business page (posts confirmed for its Location, older ones included). Members of the page
 * can show the hidden posts and hide/unhide a post from this wall only (it stays in the general feed). Used on the
 * page itself and in the « Publications » tab of the representative dashboard (`startWithHidden`).
 */
@Component({
  selector: 'app-page-wall',
  standalone: true,
  imports: [FormsModule, RouterLink, AvatarComponent, MediaGalleryComponent],
  template: `
    <section class="business-wall" aria-labelledby="wall-title">
      <div class="section-heading">
        <div>
          <p class="eyebrow">Mur</p>
          <h2 id="wall-title">{{ title() }}</h2>
          <p class="muted small wall-explainer">
            Les publications dont le lieu confirmé est cet établissement, y compris celles écrites avant la création de la page.
            @if (page().member) {
              Masquer une publication ne la retire que de ce mur : elle reste dans le fil général et sur le profil de son auteur.
            }
          </p>
        </div>
        @if (page().member) {
          <label class="wall-toggle small">
            <input type="checkbox" [checked]="showHidden()" (change)="toggleHidden()" />
            Afficher les publications masquées
          </label>
        }
      </div>

      @if (wallError(); as m) {
        <div class="banner banner-error" role="alert">
          <strong>{{ m }}</strong>
          <button type="button" class="btn btn-ghost" (click)="loadWall(true)">Réessayer</button>
        </div>
      }
      @if (wallActionError(); as m) { <div class="banner banner-error" role="alert">{{ m }}</div> }

      @if (wallLoading() && !posts().length) {
        <div class="card skeleton" aria-hidden="true"><div></div><div></div><div></div></div>
      } @else if (!wallError()) {
        @for (p of posts(); track p.id) {
          <article class="card post post-card wall-post" [class.wall-post-hidden]="p.hidden">
            <header class="post-head">
              <app-avatar [name]="p.authorName" [userId]="p.authorId" />
              <div class="post-author">
                <strong>{{ p.authorName }}</strong>
                <span class="muted small" [title]="date(p.createdAt)">
                  {{ ago(p.createdAt) }}@if (wasEdited(p.createdAt, p.updatedAt)) { · modifié }
                </span>
              </div>
              @if (p.hidden) {
                <span class="pill pill-deleted" [title]="p.hiddenReason ? 'Motif : ' + p.hiddenReason : ''">Masquée sur ce mur</span>
              }
            </header>
            <p class="post-content">{{ p.content }}</p>
            <app-media-gallery [media]="p.media" />
            @if (p.hidden && p.hiddenReason) { <p class="muted small">Motif : {{ p.hiddenReason }}</p> }

            @if (hidingId() === p.id) {
              <label class="field">
                <span class="label">Motif (facultatif, visible des représentants de la page)</span>
                <input [name]="'hide-reason-' + p.id" [maxlength]="hideMax" [ngModel]="hideReason()" (ngModelChange)="hideReason.set($event)"
                       placeholder="Ex. : hors sujet" />
              </label>
            }
            <footer class="post-foot">
              <a class="post-discussion-link" [routerLink]="['/posts', p.id]">Voir la discussion <span aria-hidden="true">→</span></a>
              @if (page().member) {
                <div class="actions">
                  @if (p.hidden) {
                    <button type="button" class="btn btn-ghost btn-small" (click)="unhide(p)" [disabled]="busyPostId() === p.id">
                      {{ busyPostId() === p.id ? '…' : 'Afficher à nouveau' }}
                    </button>
                  } @else if (hidingId() === p.id) {
                    <button type="button" class="btn btn-ghost btn-small" (click)="hidingId.set(null)">Annuler</button>
                    <button type="button" class="btn btn-danger btn-small" (click)="hide(p)" [disabled]="busyPostId() === p.id">
                      {{ busyPostId() === p.id ? 'Masquage…' : 'Confirmer' }}
                    </button>
                  } @else {
                    <button type="button" class="btn btn-ghost btn-small" (click)="startHide(p)">Masquer de ce mur</button>
                  }
                </div>
              }
            </footer>
          </article>
        } @empty {
          <div class="card empty">
            <p><strong>Aucune publication sur ce mur pour l'instant.</strong></p>
            <p class="muted small">Une publication y apparaît quand son lieu confirmé est cet établissement.</p>
          </div>
        }
        @if (wallHasMore()) {
          <div class="wall-more">
            <button type="button" class="btn btn-ghost" (click)="loadWall(false)" [disabled]="wallLoading()">
              {{ wallLoading() ? 'Chargement…' : 'Afficher plus' }}
            </button>
          </div>
        }
      }
    </section>
  `,
})
export class PageWallComponent {
  private readonly api = inject(BusinessApiService);

  readonly page = input.required<BusinessPage>();
  readonly title = input('Ce que dit la communauté');
  /** Members only: open with the hidden posts shown (dashboard). */
  readonly startWithHidden = input(false);
  /** A post was hidden or shown again (the parent reloads its history). */
  readonly changed = output<void>();

  readonly hideMax = HIDE_REASON_MAX_LENGTH;
  readonly ago = relativeTime;
  readonly wasEdited = wasEdited;

  readonly posts = signal<WallPost[]>([]);
  readonly wallLoading = signal(false);
  readonly wallError = signal<string | null>(null);
  readonly wallHasMore = signal(false);
  readonly showHidden = signal(false);
  readonly wallActionError = signal<string | null>(null);
  readonly hidingId = signal<number | null>(null);
  readonly hideReason = signal('');
  readonly busyPostId = signal<number | null>(null);

  private nextWallPage = 0;
  /** Bumped by a reload, so an answer to an older request is ignored. */
  private wallGeneration = 0;
  private loadedPageId: number | null = null;

  constructor() {
    effect(() => {
      const page = this.page();
      const withHidden = this.startWithHidden();
      untracked(() => {
        // Only a different page restarts the wall (a branding or information change keeps it).
        if (page.id === this.loadedPageId) return;
        this.loadedPageId = page.id;
        this.showHidden.set(withHidden && page.member);
        this.posts.set([]);
        this.loadWall(true);
      });
    }, { allowSignalWrites: true });
  }

  toggleHidden(): void {
    this.showHidden.update(v => !v);
    this.loadWall(true);
  }

  /** `reset` reloads from the first page (after a hide/unhide or the toggle); otherwise loads the next page. */
  loadWall(reset: boolean): void {
    const b = this.page();
    const generation = reset ? ++this.wallGeneration : this.wallGeneration;
    if (reset) {
      this.nextWallPage = 0;
      this.wallError.set(null);
    }
    this.wallLoading.set(true);
    this.api.wall(b.id, this.nextWallPage, BUSINESS_PAGE_SIZE, this.showHidden() && b.member).subscribe({
      next: p => {
        if (generation !== this.wallGeneration) return;
        this.posts.update(shown => (reset ? p.items : appendWall(shown, p.items)));
        this.nextWallPage = p.page + 1;
        this.wallHasMore.set(p.items.length > 0 && p.page + 1 < p.totalPages);
        this.wallLoading.set(false);
      },
      error: err => {
        if (generation !== this.wallGeneration) return;
        if (reset) this.posts.set([]);
        this.wallError.set(businessErrorMessage(toUiError(err)));
        this.wallLoading.set(false);
      },
    });
  }

  startHide(p: WallPost): void {
    this.hidingId.set(p.id);
    this.hideReason.set('');
    this.wallActionError.set(null);
  }

  hide(p: WallPost): void {
    if (this.busyPostId() !== null) return;
    this.busyPostId.set(p.id);
    this.wallActionError.set(null);
    this.api.hide(this.page().id, p.id, this.hideReason()).subscribe({
      next: () => this.afterWallAction(),
      error: err => this.wallActionFailed(err),
    });
  }

  unhide(p: WallPost): void {
    if (this.busyPostId() !== null) return;
    this.busyPostId.set(p.id);
    this.wallActionError.set(null);
    this.api.unhide(this.page().id, p.id).subscribe({
      next: () => this.afterWallAction(),
      error: err => this.wallActionFailed(err),
    });
  }

  private afterWallAction(): void {
    this.busyPostId.set(null);
    this.hidingId.set(null);
    this.loadWall(true);
    this.changed.emit();
  }

  private wallActionFailed(err: unknown): void {
    this.busyPostId.set(null);
    const error = toUiError(err);
    this.wallActionError.set(
      error.status === 403 ? 'Seuls les représentants de la page peuvent gérer son mur.' : businessErrorMessage(error),
    );
  }

  date(iso: string | null): string {
    return iso ? fullDate(iso) : '';
  }
}
