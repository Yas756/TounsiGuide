import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { signal } from '@angular/core';
import { of } from 'rxjs';
import { manageTabOf, PageManagePage } from './page-manage.page';
import { AuthService } from '../../core/auth.service';
import { BusinessApiService } from '../../core/business-api.service';
import { MediaApiService } from '../../core/media-api.service';
import { UserDirectoryService } from '../../core/user-directory.service';
import { BusinessPage } from '../../core/business.model';

describe('PageManagePage', () => {
  const page = (member: boolean): BusinessPage => ({
    id: 30, locationId: 14, location: null, name: 'Café des Délices', description: null, openingHours: null, phone: null,
    email: null, website: null, address: null, status: 'ACTIVE', verifiedAt: null, createdAt: '', updatedAt: '',
    member, memberRole: member ? 'OWNER' : null,
  });

  function render(member: boolean, admin: boolean, tab?: string) {
    const api = jasmine.createSpyObj<BusinessApiService>('BusinessApiService', ['get', 'stats', 'wall', 'history']);
    api.get.and.returnValue(of(page(member)));
    api.stats.and.returnValue(of({
      pageId: 30, ratingAverage: 4.5, ratingCount: 2, ratingDistribution: [0, 0, 0, 1, 1], wallPostCount: 7,
      hiddenPostCount: 1, memberCount: 1, lastUpdatedAt: '2026-11-20T10:00:00Z', lastActivityAt: null,
    }));
    api.history.and.returnValue(of({ items: [], page: 0, size: 20, totalElements: 0, totalPages: 0 }));
    TestBed.configureTestingModule({
      imports: [PageManagePage],
      providers: [
        provideRouter([]),
        { provide: BusinessApiService, useValue: api },
        { provide: AuthService, useValue: { isAdmin: signal(admin), user: signal(null) } },
        { provide: MediaApiService, useValue: {} },
        { provide: UserDirectoryService, useValue: { get: () => of(null) } },
      ],
    });
    const router = TestBed.inject(Router);
    spyOn(router, 'navigate').and.resolveTo(true);
    const fixture = TestBed.createComponent(PageManagePage);
    fixture.componentRef.setInput('id', '30');
    if (tab) fixture.componentRef.setInput('tab', tab);
    fixture.detectChanges();
    fixture.detectChanges();
    return { el: fixture.nativeElement as HTMLElement, api, router };
  }

  it('reads the tab from ?tab= (Aperçu by default)', () => {
    expect(manageTabOf(undefined)).toBe('apercu');
    expect(manageTabOf('marque')).toBe('marque');
    expect(manageTabOf('nope')).toBe('apercu');
  });

  it('shows the key figures to a member', () => {
    const { el } = render(true, false);
    expect(el.textContent).toContain('4,5 / 5');
    expect(el.textContent).toContain('Publications masquées');
    expect(el.querySelectorAll('[role=tab]').length).toBe(5);
  });

  it('opens the full history tab with ?tab=historique', () => {
    const { el, api } = render(true, false, 'historique');
    expect(api.history).toHaveBeenCalledWith(30, 0, 20, true);
    expect(el.textContent).toContain('Historique de la page');
  });

  it('lets an Admin in, but sends anyone else to /forbidden', () => {
    expect(render(false, true).router.navigate).not.toHaveBeenCalled();
    TestBed.resetTestingModule();
    expect(render(false, false).router.navigate).toHaveBeenCalledWith(['/forbidden']);
  });
});
