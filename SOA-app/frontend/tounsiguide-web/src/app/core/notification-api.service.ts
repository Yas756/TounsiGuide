import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Page, toPage } from './page.model';

export type NotificationType = 'PRECISION_REQUEST' | 'PRECISION_RESPONSE' | 'COMMENT_REPLY' | 'POST_COMMENT';

/** A notification of the logged-in member (Community Service, GET /api/v1/notifications). */
export interface AppNotification {
  id: number;
  type: NotificationType;
  actorId: string | null;
  actorName: string | null;
  postId: number | null;
  commentId: number | null;
  message: string;
  read: boolean;
  createdAt: string;
}

@Injectable({ providedIn: 'root' })
export class NotificationApiService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiBaseUrl}/api/v1/notifications`;

  list(page = 0, size = 20): Observable<Page<AppNotification>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<unknown>(this.url, { params }).pipe(map(raw => toPage<AppNotification>(raw as never, size)));
  }

  unreadCount(): Observable<number> {
    return this.http.get<{ unread: number }>(`${this.url}/unread-count`).pipe(map(r => r.unread ?? 0));
  }

  markRead(id: number): Observable<AppNotification> {
    return this.http.post<AppNotification>(`${this.url}/${id}/read`, null);
  }

  markAllRead(): Observable<number> {
    return this.http.post<{ updated: number }>(`${this.url}/read-all`, null).pipe(map(r => r.updated ?? 0));
  }
}
