import { HttpClient, HttpEvent, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { ApiMedia, MediaPurpose } from './api-media.model';

/**
 * Step 1 of attaching a photo or video: upload the file, get an id back.
 * Step 2 is sending that id in `mediaIds` when the post or comment is created or edited.
 * With a `purpose` the file is a profile picture or an official page image instead (image only, 5 MB, kept until
 * replaced, never attachable to a post).
 */
@Injectable({ providedIn: 'root' })
export class MediaApiService {
  private readonly http = inject(HttpClient);
  private readonly mediaUrl = `${environment.apiBaseUrl}/api/v1/media`;

  /** Emits progress events, then the HttpResponse whose body is the stored media. */
  upload(file: File, purpose?: MediaPurpose): Observable<HttpEvent<ApiMedia>> {
    const body = new FormData();
    body.append('file', file, file.name);
    const params = purpose ? new HttpParams().set('purpose', purpose) : undefined;
    return this.http.post<ApiMedia>(this.mediaUrl, body, { reportProgress: true, observe: 'events', params });
  }
}
