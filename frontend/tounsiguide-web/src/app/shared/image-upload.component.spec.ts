import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpErrorResponse, HttpEvent, HttpEventType, HttpResponse } from '@angular/common/http';
import { of, throwError } from 'rxjs';
import { IMAGE_SIZE_ERROR, IMAGE_TYPE_ERROR, ImageUploadComponent, validateImageFile } from './image-upload.component';
import { MediaApiService } from '../core/media-api.service';
import { ApiMedia } from '../core/api-media.model';

describe('ImageUploadComponent', () => {
  const media: ApiMedia = { id: 'm1', type: 'IMAGE', url: '/api/v1/media/m1/file', contentType: 'image/png', sizeBytes: 3 };
  let api: jasmine.SpyObj<MediaApiService>;
  let fixture: ComponentFixture<ImageUploadComponent>;

  beforeEach(() => {
    api = jasmine.createSpyObj<MediaApiService>('MediaApiService', ['upload']);
    TestBed.configureTestingModule({ imports: [ImageUploadComponent], providers: [{ provide: MediaApiService, useValue: api }] });
    fixture = TestBed.createComponent(ImageUploadComponent);
    fixture.componentRef.setInput('purpose', 'AVATAR');
    fixture.detectChanges();
  });

  const file = (type: string, size: number) => new File([new Uint8Array(size)], 'f', { type });
  const text = () => (fixture.nativeElement as HTMLElement).textContent ?? '';

  it('validates the type and the size like the server', () => {
    expect(validateImageFile({ type: 'image/png', size: 100 })).toBeNull();
    expect(validateImageFile({ type: 'image/gif', size: 100 })).toBe(IMAGE_TYPE_ERROR);
    expect(validateImageFile({ type: 'video/mp4', size: 100 })).toBe(IMAGE_TYPE_ERROR);
    expect(validateImageFile({ type: 'image/jpeg', size: 5 * 1024 * 1024 + 1 })).toBe(IMAGE_SIZE_ERROR);
  });

  it('refuses a wrong file in French without uploading it', () => {
    fixture.componentInstance.choose(file('application/pdf', 10));
    fixture.detectChanges();
    expect(api.upload).not.toHaveBeenCalled();
    expect(text()).toContain('Format non accepté');
  });

  it('uploads with the purpose and emits the stored media', () => {
    const progress: HttpEvent<ApiMedia> = { type: HttpEventType.UploadProgress, loaded: 1, total: 2 };
    api.upload.and.returnValue(of(progress, new HttpResponse({ body: media })));
    const emitted: ApiMedia[] = [];
    fixture.componentInstance.uploaded.subscribe(m => emitted.push(m));

    fixture.componentInstance.choose(file('image/png', 10));

    expect(api.upload).toHaveBeenCalledWith(jasmine.any(File), 'AVATAR');
    expect(emitted).toEqual([media]);
  });

  it('shows the server message on failure', () => {
    api.upload.and.returnValue(throwError(() => new HttpErrorResponse({
      status: 400,
      error: { status: 400, code: 'VALIDATION_ERROR', message: 'x', path: '', timestamp: '', details: { file: 'La photo dépasse 5 Mo.' } },
    })));
    fixture.componentInstance.choose(file('image/png', 10));
    fixture.detectChanges();
    expect(text()).toContain('La photo dépasse 5 Mo.');
  });

  it('Retirer clears the preview and emits removed', () => {
    fixture.componentRef.setInput('currentUrl', '/api/v1/media/old/file');
    fixture.detectChanges();
    let removed = false;
    fixture.componentInstance.removed.subscribe(() => (removed = true));
    const buttons = Array.from((fixture.nativeElement as HTMLElement).querySelectorAll('button'));
    buttons.find(b => b.textContent?.includes('Retirer'))!.click();
    fixture.detectChanges();
    expect(removed).toBeTrue();
    expect((fixture.nativeElement as HTMLElement).querySelector('img')).toBeNull();
  });
});
