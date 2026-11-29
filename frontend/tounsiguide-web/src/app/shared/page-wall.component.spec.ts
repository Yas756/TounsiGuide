import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { appendWall, PageWallComponent } from './page-wall.component';
import { BusinessApiService } from '../core/business-api.service';
import { UserDirectoryService } from '../core/user-directory.service';
import { BusinessPage, WallPost } from '../core/business.model';

describe('PageWallComponent', () => {
  const page = (member: boolean): BusinessPage => ({
    id: 30, locationId: 14, location: null, name: 'Café', description: null, openingHours: null, phone: null, email: null,
    website: null, address: null, status: 'ACTIVE', verifiedAt: null, createdAt: '', updatedAt: '', member, memberRole: member ? 'OWNER' : null,
  });
  const wallPost = (id: number, hidden = false): WallPost => ({
    id, content: `Post ${id}`, authorId: 'a', authorName: 'Sarra', locationId: 14, createdAt: '2026-10-01T10:00:00Z',
    updatedAt: '2026-10-01T10:00:00Z', media: [], hidden, hiddenReason: hidden ? 'Hors sujet' : null, hiddenAt: null,
  });
  let api: jasmine.SpyObj<BusinessApiService>;

  function render(member: boolean, startWithHidden = false): ComponentFixture<PageWallComponent> {
    const posts = [wallPost(9), wallPost(5, true)];
    api = jasmine.createSpyObj<BusinessApiService>('BusinessApiService', ['wall', 'hide', 'unhide']);
    api.wall.and.callFake((_id, _p, _s, includeHidden) => {
      const items = includeHidden ? posts : posts.filter(p => !p.hidden);
      return of({ items, page: 0, size: 20, totalElements: items.length, totalPages: 1 });
    });
    TestBed.configureTestingModule({
      imports: [PageWallComponent],
      providers: [provideRouter([]), { provide: BusinessApiService, useValue: api }, { provide: UserDirectoryService, useValue: { get: () => of(null) } }],
    });
    const fixture = TestBed.createComponent(PageWallComponent);
    fixture.componentRef.setInput('page', page(member));
    fixture.componentRef.setInput('startWithHidden', startWithHidden);
    fixture.detectChanges();
    fixture.detectChanges();
    return fixture;
  }

  it('opens with the hidden posts for a member when asked (dashboard)', () => {
    const fixture = render(true, true);
    expect(api.wall).toHaveBeenCalledWith(30, 0, 20, true);
    expect((fixture.nativeElement as HTMLElement).querySelectorAll('.wall-post-hidden').length).toBe(1);
  });

  it('never asks the hidden posts for a visitor', () => {
    render(false, true);
    expect(api.wall).toHaveBeenCalledWith(30, 0, 20, false);
  });

  it('hides with the reason, reloads and tells the parent', () => {
    const fixture = render(true);
    api.hide.and.returnValue(of({ pageId: 30, postId: 9, hidden: true, reason: 'Pub', actorId: 'u1', actorName: 'Sarra', changedAt: '' }));
    let changed = 0;
    fixture.componentInstance.changed.subscribe(() => changed++);

    fixture.componentInstance.startHide(wallPost(9));
    fixture.componentInstance.hideReason.set('Pub');
    fixture.componentInstance.hide(wallPost(9));

    expect(api.hide).toHaveBeenCalledWith(30, 9, 'Pub');
    expect(api.wall.calls.count()).toBe(2);
    expect(changed).toBe(1);
  });

  it('appends pages without repeating a post', () => {
    expect(appendWall([wallPost(9), wallPost(8)], [wallPost(8), wallPost(7)]).map(p => p.id)).toEqual([9, 8, 7]);
  });
});
