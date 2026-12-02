import { ComponentFixture, TestBed } from '@angular/core/testing';
import { signal } from '@angular/core';
import { of } from 'rxjs';
import { AvatarComponent } from './avatar.component';
import { AuthService } from '../core/auth.service';
import { UserDirectoryService } from '../core/user-directory.service';

describe('AvatarComponent', () => {
  let directory: jasmine.SpyObj<UserDirectoryService>;

  function render(inputs: Record<string, unknown>, me: { id: string; avatarUrl: string | null } | null = null): ComponentFixture<AvatarComponent> {
    directory = jasmine.createSpyObj<UserDirectoryService>('UserDirectoryService', ['get']);
    directory.get.and.returnValue(of({ id: 'u2', displayName: 'Bilel', avatarUrl: '/api/v1/media/b/file' }));
    TestBed.configureTestingModule({
      imports: [AvatarComponent],
      providers: [
        { provide: UserDirectoryService, useValue: directory },
        { provide: AuthService, useValue: { user: signal(me) } },
      ],
    });
    const fixture = TestBed.createComponent(AvatarComponent);
    for (const [k, v] of Object.entries(inputs)) fixture.componentRef.setInput(k, v);
    fixture.detectChanges();
    fixture.detectChanges();
    return fixture;
  }

  const el = (f: ComponentFixture<AvatarComponent>) => f.nativeElement.querySelector('.avatar') as HTMLElement;

  it('shows the initials without picture', () => {
    const f = render({ name: 'Sarra Ben Ali' });
    expect(el(f).textContent?.trim()).toBe('SB');
    expect(el(f).querySelector('img')).toBeNull();
    expect(directory.get).not.toHaveBeenCalled();
  });

  it('shows the picture of another member from the directory, with the size class', () => {
    const f = render({ name: 'Bilel', userId: 'u2', size: 'lg' });
    expect(directory.get).toHaveBeenCalledWith('u2');
    expect(el(f).querySelector('img')?.getAttribute('src')).toContain('/api/v1/media/b/file');
    expect(el(f).classList).toContain('avatar-lg');
  });

  it('uses the session picture for the current user without asking the directory', () => {
    const f = render({ name: 'Moi', userId: 'me' }, { id: 'me', avatarUrl: '/api/v1/media/me/file' });
    expect(directory.get).not.toHaveBeenCalled();
    expect(el(f).querySelector('img')?.getAttribute('src')).toContain('/api/v1/media/me/file');
  });

  it('prefers src and falls back to the initials when the image fails', () => {
    const f = render({ name: 'Café Roma', src: '/api/v1/media/logo/file', userId: 'u2' });
    expect(directory.get).not.toHaveBeenCalled();
    el(f).querySelector('img')!.dispatchEvent(new Event('error'));
    f.detectChanges();
    expect(el(f).querySelector('img')).toBeNull();
    expect(el(f).textContent?.trim()).toBe('CR');
  });
});
