import { Component, DestroyRef, effect, HostListener, inject, signal, untracked } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { AppNotification, NotificationApiService } from '../core/notification-api.service';
import { AvatarComponent } from './avatar.component';
import { relativeTime } from './format';

/**
 * Header bell (Note 1): the number of unread notifications, and a list that opens on click. Clicking a notification
 * marks it read and opens the post at the comment (/posts/12#comment-34). The count is refreshed every minute while
 * logged in; a failure only hides the number.
 */
@Component({
  selector: 'app-notification-bell',
  standalone: true,
  imports: [AvatarComponent],
  styles: [`
    :host { position: relative; display: inline-flex; }
    .bell { position: relative; border: 1px solid var(--line); background: var(--surface-raised, #fff); border-radius: 999px;
      width: 2.2rem; height: 2.2rem; display: inline-grid; place-items: center; cursor: pointer; color: inherit; }
    .bell svg { width: 1.15rem; height: 1.15rem; }
    .bell:focus-visible { outline: 2px solid var(--focus); }
    .count { position: absolute; top: -.3rem; right: -.35rem; min-width: 1.15rem; height: 1.15rem; padding: 0 .25rem;
      border-radius: 999px; background: var(--primary); color: var(--primary-foreground); font-size: .68rem; font-weight: 700;
      display: grid; place-items: center; }
    .panel { position: absolute; right: 0; top: calc(100% + .4rem); width: min(22rem, calc(100vw - 2rem)); z-index: 50;
      background: var(--surface-raised, #fff); border: 1px solid var(--line); border-radius: var(--radius-md);
      box-shadow: 0 10px 30px rgba(36, 31, 27, .14); overflow: hidden; }
    .panel-head { display: flex; justify-content: space-between; align-items: center; padding: .6rem .8rem;
      border-bottom: 1px solid var(--line); }
    .panel-head strong { font-size: .9rem; }
    ul { list-style: none; margin: 0; padding: 0; max-height: 22rem; overflow-y: auto; }
    li button { display: flex; gap: .55rem; width: 100%; text-align: left; border: 0; background: none; padding: .6rem .8rem;
      cursor: pointer; color: inherit; font: inherit; border-bottom: 1px solid var(--line); }
    li button:hover, li button:focus-visible { background: var(--muted-surface); }
    li.unread button { background: var(--primary-soft); }
    .msg { font-size: .85rem; display: block; }
    .empty { padding: 1rem .8rem; }
  `],
  template: `
    <button type="button" class="bell" (click)="toggle($event)" [attr.aria-expanded]="open()"
            [attr.aria-label]="unread() ? 'Notifications, ' + unread() + ' non lue(s)' : 'Notifications'" title="Notifications">
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
        <path d="M18 8a6 6 0 10-12 0c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.7 21a2 2 0 01-3.4 0"/>
      </svg>
      @if (unread() > 0) { <span class="count" aria-hidden="true">{{ unread() > 99 ? '99+' : unread() }}</span> }
    </button>
    @if (open()) {
      <div class="panel" role="dialog" aria-label="Notifications" (click)="$event.stopPropagation()">
        <div class="panel-head">
          <strong>Notifications</strong>
          @if (unread() > 0) { <button type="button" class="btn-text small" (click)="readAll()">Tout marquer comme lu</button> }
        </div>
        @if (loading()) {
          <p class="empty muted small">Chargement…</p>
        } @else if (failed()) {
          <p class="empty muted small">Les notifications ne répondent pas pour le moment.</p>
        } @else {
          <ul>
            @for (n of items(); track n.id) {
              <li [class.unread]="!n.read">
                <button type="button" (click)="openNotification(n)">
                  <app-avatar [name]="n.actorName || 'TounsiGuide'" [userId]="n.actorId" size="sm" />
                  <span>
                    <span class="msg">{{ n.message }}</span>
                    <span class="muted small">{{ ago(n.createdAt) }}</span>
                  </span>
                </button>
              </li>
            } @empty {
              <li class="empty muted small">Aucune notification pour l'instant.</li>
            }
          </ul>
        }
      </div>
    }
  `,
})
export class NotificationBellComponent {
  static readonly REFRESH_MS = 60_000;

  private readonly api = inject(NotificationApiService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly unread = signal(0);
  readonly open = signal(false);
  readonly items = signal<AppNotification[]>([]);
  readonly loading = signal(false);
  readonly failed = signal(false);
  protected readonly ago = relativeTime;
  private timer?: ReturnType<typeof setInterval>;

  constructor() {
    effect(() => {
      const loggedIn = this.auth.isLoggedIn();
      untracked(() => {
        clearInterval(this.timer);
        if (!loggedIn) {
          this.unread.set(0);
          this.items.set([]);
          this.open.set(false);
          return;
        }
        this.refreshCount();
        this.timer = setInterval(() => this.refreshCount(), NotificationBellComponent.REFRESH_MS);
      });
    });
    inject(DestroyRef).onDestroy(() => clearInterval(this.timer));
  }

  refreshCount(): void {
    this.api.unreadCount().subscribe({ next: n => this.unread.set(n), error: () => {} });
  }

  toggle(event: Event): void {
    event.stopPropagation();
    const next = !this.open();
    this.open.set(next);
    if (next) this.load();
  }

  private load(): void {
    this.loading.set(true);
    this.failed.set(false);
    this.api.list(0, 20).subscribe({
      next: page => {
        this.items.set(page.items);
        this.loading.set(false);
      },
      error: () => {
        this.failed.set(true);
        this.loading.set(false);
      },
    });
  }

  openNotification(n: AppNotification): void {
    this.open.set(false);
    if (!n.read) {
      this.items.update(list => list.map(x => (x.id === n.id ? { ...x, read: true } : x)));
      this.unread.update(c => Math.max(0, c - 1));
      this.api.markRead(n.id).subscribe({ error: () => this.refreshCount() });
    }
    if (n.postId !== null) {
      this.router.navigate(['/posts', n.postId], n.commentId !== null ? { fragment: 'comment-' + n.commentId } : {});
    }
  }

  readAll(): void {
    this.items.update(list => list.map(x => ({ ...x, read: true })));
    this.unread.set(0);
    this.api.markAllRead().subscribe({ error: () => this.refreshCount() });
  }

  /** A click anywhere else closes the list. */
  @HostListener('document:click')
  close(): void {
    this.open.set(false);
  }
}
