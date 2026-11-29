import { HttpEventType, HttpResponse } from '@angular/common/http';
import { Component, computed, inject, input, OnDestroy, output, signal } from '@angular/core';
import { Subscription } from 'rxjs';
import { ApiMedia, MEDIA_LIMITS, MediaPurpose, mediaPathSrc, PURPOSE_IMAGE_MAX_BYTES } from '../core/api-media.model';
import { MediaApiService } from '../core/media-api.service';
import { toUiError } from '../core/api-error.model';

export const IMAGE_TYPE_ERROR = 'Format non accepté : choisissez une image JPEG, PNG ou WebP.';
export const IMAGE_SIZE_ERROR = "L'image dépasse 5 Mo. Choisissez une image plus légère.";

/** Same checks as the Community Service for a profile picture or page image; null when the file is fine. */
export function validateImageFile(file: Pick<File, 'type' | 'size'>): string | null {
  if (!(MEDIA_LIMITS.imageTypes as readonly string[]).includes(file.type)) return IMAGE_TYPE_ERROR;
  if (file.size > PURPOSE_IMAGE_MAX_BYTES) return IMAGE_SIZE_ERROR;
  if (file.size === 0) return 'Le fichier est vide.';
  return null;
}

/**
 * Chooses and uploads ONE image for a given purpose (profile picture, page logo, cover or background):
 * preview, progress bar, French errors for the type and the size, and a « Retirer » action.
 * It only uploads: the parent saves the returned media id (PUT /users/me/avatar, PUT …/branding).
 */
@Component({
  selector: 'app-image-upload',
  standalone: true,
  template: `
    <div class="image-upload" [class.image-upload-wide]="shape() === 'wide'" [class.image-upload-round]="shape() === 'round'">
      <div class="image-upload-preview" [class.empty]="!preview()">
        @if (preview(); as p) {
          <img [src]="p" alt="Aperçu de l'image" />
        } @else {
          <span class="muted small">{{ emptyText() }}</span>
        }
        @if (uploading()) {
          <span class="image-upload-progress" [style.width.%]="progress()" aria-hidden="true"></span>
        }
      </div>
      <div class="image-upload-actions">
        <label class="btn btn-ghost btn-small image-upload-choose" [class.disabled]="disabled() || uploading()">
          <input type="file" [accept]="accept" (change)="onFile($event)" [disabled]="disabled() || uploading()" />
          {{ uploading() ? 'Envoi… ' + progress() + ' %' : (preview() ? 'Changer' : chooseText()) }}
        </label>
        @if (preview() && !uploading()) {
          <button type="button" class="btn btn-ghost btn-small" (click)="remove()" [disabled]="disabled()">Retirer</button>
        }
      </div>
      @if (error(); as e) { <span class="field-error" role="alert">{{ e }}</span> }
      <span class="hint muted small">JPEG, PNG ou WebP · 5 Mo maximum.</span>
    </div>
  `,
  styles: [`
    .image-upload { display: grid; gap: .45rem; }
    .image-upload-preview { position: relative; width: 112px; height: 112px; border-radius: var(--radius-sm); overflow: hidden; background: var(--muted-surface); border: 1px solid var(--line); display: grid; place-items: center; text-align: center; padding: 0; }
    .image-upload-round .image-upload-preview { border-radius: 50%; }
    .image-upload-wide .image-upload-preview { width: 100%; max-width: 520px; height: auto; aspect-ratio: 3 / 1; }
    .image-upload-preview img { width: 100%; height: 100%; object-fit: cover; display: block; }
    .image-upload-preview.empty span { padding: .4rem; }
    .image-upload-progress { position: absolute; left: 0; bottom: 0; height: 4px; background: var(--brand); transition: width .2s; }
    .image-upload-actions { display: flex; gap: .4rem; flex-wrap: wrap; align-items: center; }
    .image-upload-choose { position: relative; cursor: pointer; }
    .image-upload-choose.disabled { opacity: .55; cursor: default; }
    .image-upload-choose input { position: absolute; width: 1px; height: 1px; opacity: 0; }
    .image-upload-choose:focus-within { outline: 2px solid var(--focus); outline-offset: 2px; }
  `],
})
export class ImageUploadComponent implements OnDestroy {
  private readonly mediaApi = inject(MediaApiService);

  readonly purpose = input.required<MediaPurpose>();
  /** The image already saved (path or URL), shown until another one is chosen. */
  readonly currentUrl = input<string | null | undefined>(null);
  readonly shape = input<'square' | 'round' | 'wide'>('square');
  readonly chooseText = input('Choisir une image');
  readonly emptyText = input('Aucune image');
  readonly disabled = input(false);

  /** The stored media, once the upload is finished. */
  readonly uploaded = output<ApiMedia>();
  /** « Retirer » was clicked: the parent clears the image. */
  readonly removed = output<void>();

  readonly accept = MEDIA_LIMITS.imageTypes.join(',');
  readonly progress = signal(0);
  readonly uploading = signal(false);
  readonly error = signal<string | null>(null);
  /** Local preview of the chosen file, or the uploaded / removed state. undefined = show currentUrl. */
  private readonly localPreview = signal<string | null | undefined>(undefined);
  private objectUrl: string | null = null;
  private upload?: Subscription;

  readonly preview = computed(() => {
    const local = this.localPreview();
    return local === undefined ? mediaPathSrc(this.currentUrl()) : local;
  });

  onFile(event: Event): void {
    const inputEl = event.target as HTMLInputElement;
    const file = inputEl.files?.[0];
    inputEl.value = '';
    if (file) this.choose(file);
  }

  /** Checks then uploads the file (public for tests). */
  choose(file: File): void {
    this.error.set(null);
    const problem = validateImageFile(file);
    if (problem) {
      this.error.set(problem);
      return;
    }
    this.setPreview(file);
    this.uploading.set(true);
    this.progress.set(0);
    this.upload?.unsubscribe();
    this.upload = this.mediaApi.upload(file, this.purpose()).subscribe({
      next: event => {
        if (event.type === HttpEventType.UploadProgress && event.total) {
          this.progress.set(Math.round((100 * event.loaded) / event.total));
        } else if (event instanceof HttpResponse && event.body) {
          this.uploading.set(false);
          this.progress.set(100);
          this.uploaded.emit(event.body);
        }
      },
      error: err => {
        this.uploading.set(false);
        this.clearObjectUrl();
        this.localPreview.set(undefined);
        const error = toUiError(err);
        this.error.set(error.details['file'] ?? error.details['purpose'] ?? (error.status === 413 ? IMAGE_SIZE_ERROR : error.message));
      },
    });
  }

  remove(): void {
    this.upload?.unsubscribe();
    this.uploading.set(false);
    this.error.set(null);
    this.clearObjectUrl();
    this.localPreview.set(null);
    this.removed.emit();
  }

  /** Back to the saved image (the parent cancelled its changes). */
  reset(): void {
    this.upload?.unsubscribe();
    this.uploading.set(false);
    this.error.set(null);
    this.clearObjectUrl();
    this.localPreview.set(undefined);
  }

  ngOnDestroy(): void {
    this.upload?.unsubscribe();
    this.clearObjectUrl();
  }

  private setPreview(file: File): void {
    this.clearObjectUrl();
    try {
      this.objectUrl = URL.createObjectURL(file);
      this.localPreview.set(this.objectUrl);
    } catch {
      this.localPreview.set(undefined);
    }
  }

  private clearObjectUrl(): void {
    if (this.objectUrl) URL.revokeObjectURL(this.objectUrl);
    this.objectUrl = null;
  }
}
