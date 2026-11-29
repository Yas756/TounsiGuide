import { Component, computed, effect, inject, input, signal, untracked } from '@angular/core';
import { mediaPathSrc } from '../core/api-media.model';
import { AuthService } from '../core/auth.service';
import { UserDirectoryService } from '../core/user-directory.service';
import { initials } from './format';

export type AvatarSize = 'sm' | 'md' | 'lg' | 'xl';

/**
 * A round picture for a person (or a page logo). It shows, in this order: `src` when given; otherwise the profile
 * picture of `userId` (the session user's own picture comes from the session, other members' from the user
 * directory, one batched call per screen); otherwise the initials of `name`. A picture that fails to load falls
 * back to the initials.
 */
@Component({
  selector: 'app-avatar',
  standalone: true,
  template: `<span [class]="'avatar avatar-' + size()" aria-hidden="true">@if (url(); as u) {<img [src]="u" alt="" loading="lazy" decoding="async" (error)="onError(u)" />} @else { {{ letters() }} }</span>`,
})
export class AvatarComponent {
  /** Resolved defensively: some page tests provide no HttpClient, which AuthService needs. */
  private readonly auth = (() => {
    try {
      return inject(AuthService);
    } catch {
      return null;
    }
  })();
  private readonly directory = inject(UserDirectoryService);

  readonly name = input.required<string>();
  readonly userId = input<string | null | undefined>(null);
  /** A picture path (/api/v1/media/…/file) or full URL that wins over the directory. */
  readonly src = input<string | null | undefined>(null);
  readonly size = input<AvatarSize>('md');

  readonly letters = computed(() => initials(this.name()));

  /** Picture of another member, read from the directory. */
  private readonly directoryUrl = signal<string | null>(null);
  /** URLs that failed to load (the initials are shown instead). */
  private readonly failed = signal<ReadonlySet<string>>(new Set());

  /** The session user's own picture is always the fresh one (after a change in the settings). */
  private readonly ownPicture = computed(() => {
    const id = this.userId();
    const me = this.sessionUser();
    return !!id && !!me && me.id === id ? { avatarUrl: me.avatarUrl ?? null } : null;
  });

  readonly url = computed(() => {
    const own = this.ownPicture();
    const path = this.src() || (own ? own.avatarUrl : this.directoryUrl());
    const full = mediaPathSrc(path);
    return full && !this.failed().has(full) ? full : null;
  });

  constructor() {
    effect(onCleanup => {
      const id = this.userId();
      const explicit = this.src();
      const own = this.ownPicture();
      untracked(() => this.directoryUrl.set(null));
      if (!id || explicit || own) return;
      const sub = this.directory.get(id).subscribe(user => this.directoryUrl.set(user?.avatarUrl ?? null));
      onCleanup(() => sub.unsubscribe());
    }, { allowSignalWrites: true });
  }

  onError(url: string): void {
    this.failed.update(set => new Set(set).add(url));
  }

  /** Defensive: some page tests replace AuthService by a partial stub. */
  private sessionUser() {
    const user = this.auth?.user;
    return typeof user === 'function' ? user() : null;
  }
}
