import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable, of, ReplaySubject } from 'rxjs';
import { environment } from '../../environments/environment';
import { PublicUser } from './auth.model';
import { USERS_PATH } from './auth.service';

/** Same limit as the Identity Service (GET /api/v1/users/public accepts 100 ids). */
export const PUBLIC_USERS_MAX_IDS = 100;

/**
 * Names and profile pictures of other members (GET /api/v1/users/public, no token needed).
 * Every id asked during the same tick is sent in ONE request (a feed of 20 posts = one call), and the answer is
 * kept for the visit. `invalidate(id)` forgets one account, for example after a picture change.
 * A failed call answers null (the avatar shows the initials) and is retried at the next request.
 */
@Injectable({ providedIn: 'root' })
export class UserDirectoryService {
  /** Optional so that components using avatars still work in tests that provide no HttpClient. */
  private readonly http = inject(HttpClient, { optional: true });
  private readonly url = `${environment.apiBaseUrl}${USERS_PATH}/public`;

  private readonly cache = new Map<string, ReplaySubject<PublicUser | null>>();
  private readonly pending = new Set<string>();
  private scheduled = false;

  get(userId: string | null | undefined): Observable<PublicUser | null> {
    const id = (userId ?? '').trim();
    if (!id || !this.http) return of(null);
    let entry = this.cache.get(id);
    if (!entry) {
      entry = new ReplaySubject<PublicUser | null>(1);
      this.cache.set(id, entry);
      this.pending.add(id);
      this.schedule();
    }
    return entry.asObservable();
  }

  /** Forgets one account: the next get() asks the server again. */
  invalidate(userId: string): void {
    this.cache.delete(userId);
    this.pending.delete(userId);
  }

  private schedule(): void {
    if (this.scheduled) return;
    this.scheduled = true;
    queueMicrotask(() => {
      this.scheduled = false;
      this.flush();
    });
  }

  private flush(): void {
    const ids = [...this.pending];
    this.pending.clear();
    for (let start = 0; start < ids.length; start += PUBLIC_USERS_MAX_IDS) {
      this.request(ids.slice(start, start + PUBLIC_USERS_MAX_IDS));
    }
  }

  private request(ids: string[]): void {
    // The entries are captured now: an invalidate() during the call must not leave their subscribers waiting.
    const entries = ids.map(id => [id, this.cache.get(id)] as const);
    const params = new HttpParams().set('ids', ids.join(','));
    this.http!.get<PublicUser[]>(this.url, { params }).subscribe({
      next: users => {
        const byId = new Map((users ?? []).map(u => [u.id, u]));
        for (const [id, entry] of entries) {
          entry?.next(byId.get(id) ?? null);
          entry?.complete();
        }
      },
      error: () => {
        for (const [id, entry] of entries) {
          if (this.cache.get(id) === entry) this.cache.delete(id);
          entry?.next(null);
          entry?.complete();
        }
      },
    });
  }
}
