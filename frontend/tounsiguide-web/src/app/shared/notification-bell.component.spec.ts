import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of } from 'rxjs';
import { AuthService } from '../core/auth.service';
import { AppNotification, NotificationApiService } from '../core/notification-api.service';
import { UserDirectoryService } from '../core/user-directory.service';
import { NotificationBellComponent } from './notification-bell.component';

describe('NotificationBellComponent', () => {
  const notification: AppNotification = {
    id: 5, type: 'PRECISION_REQUEST', actorId: 'author-1', actorName: 'Sarra', postId: 12, commentId: 34,
    message: 'Sarra vous demande une précision sur « Café Roma ».', read: false, createdAt: '2026-11-22T10:00:00Z',
  };
  let api: jasmine.SpyObj<NotificationApiService>;
  let router: jasmine.SpyObj<Router>;

  function create() {
    api = jasmine.createSpyObj('NotificationApiService', ['unreadCount', 'list', 'markRead', 'markAllRead']);
    api.unreadCount.and.returnValue(of(2));
    api.list.and.returnValue(of({ items: [notification], page: 0, size: 20, totalElements: 1, totalPages: 1 }));
    api.markRead.and.returnValue(of({ ...notification, read: true }));
    api.markAllRead.and.returnValue(of(2));
    router = jasmine.createSpyObj('Router', ['navigate']);
    TestBed.configureTestingModule({
      imports: [NotificationBellComponent],
      providers: [
        { provide: NotificationApiService, useValue: api },
        { provide: Router, useValue: router },
        { provide: AuthService, useValue: { isLoggedIn: signal(true), user: signal(null) } },
        { provide: UserDirectoryService, useValue: { get: () => of(null) } },
      ],
    });
    const fixture = TestBed.createComponent(NotificationBellComponent);
    fixture.detectChanges();
    fixture.detectChanges();
    return fixture;
  }

  it('shows the unread count and the list on click', () => {
    const fixture = create();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('.count')?.textContent?.trim()).toBe('2');

    (el.querySelector('.bell') as HTMLButtonElement).click();
    fixture.detectChanges();

    expect(el.querySelector('.msg')?.textContent).toContain('demande une précision');
    expect(el.querySelector('li.unread')).not.toBeNull();
  });

  it('opening a notification marks it read and goes to the comment', () => {
    const fixture = create();
    const el = fixture.nativeElement as HTMLElement;
    (el.querySelector('.bell') as HTMLButtonElement).click();
    fixture.detectChanges();

    (el.querySelector('li button') as HTMLButtonElement).click();
    fixture.detectChanges();

    expect(api.markRead).toHaveBeenCalledWith(5);
    expect(router.navigate).toHaveBeenCalledWith(['/posts', 12], { fragment: 'comment-34' });
    expect(fixture.componentInstance.unread()).toBe(1);
  });

  it('marks everything read', () => {
    const fixture = create();
    fixture.componentInstance.readAll();

    expect(api.markAllRead).toHaveBeenCalled();
    expect(fixture.componentInstance.unread()).toBe(0);
  });
});
