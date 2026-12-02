import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { signal } from '@angular/core';
import { of } from 'rxjs';
import { AccountPage } from './account.page';
import { AuthService } from '../../core/auth.service';
import { BusinessApiService } from '../../core/business-api.service';
import { UserDirectoryService } from '../../core/user-directory.service';
import { BusinessPage } from '../../core/business.model';

describe('AccountPage shortcuts', () => {
  const page: BusinessPage = {
    id: 30, locationId: 14, location: null, name: 'Café des Délices', description: null, openingHours: null, phone: null,
    email: null, website: null, address: null, status: 'ACTIVE', verifiedAt: null, createdAt: '', updatedAt: '',
    member: true, memberRole: 'OWNER',
  };

  function render(roles: string[], pages: BusinessPage[]) {
    const user = { id: 'u1', email: 'a@b.tn', displayName: 'Sarra', roles, createdAt: '2026-11-01T10:00:00Z', avatarUrl: null };
    TestBed.configureTestingModule({
      imports: [AccountPage],
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: { user: signal(user), isAdmin: signal(false), hasRole: (r: string) => roles.includes(r), loadProfile: () => of(user) } },
        { provide: BusinessApiService, useValue: { mine: () => of(pages) } },
        { provide: UserDirectoryService, useValue: { get: () => of(null) } },
      ],
    });
    const fixture = TestBed.createComponent(AccountPage);
    fixture.detectChanges();
    fixture.detectChanges();
    return fixture.nativeElement as HTMLElement;
  }

  const links = (el: HTMLElement) => Array.from(el.querySelectorAll('a'));

  it('gives a representative one card per page with the direct buttons', () => {
    const el = render(['MEMBER', 'BUSINESS_REP'], [page]);

    expect(el.textContent).toContain('Mes pages');
    expect(el.textContent).toContain('Représentant');
    for (const label of ['Voir la page', 'Gérer', 'Modifier les informations', 'Personnaliser', 'Publications associées']) {
      expect(links(el).some(a => a.textContent?.trim() === label)).withContext(label).toBeTrue();
    }
    const personalize = links(el).find(a => a.textContent?.trim() === 'Personnaliser')!;
    expect(personalize.getAttribute('href')).toBe('/pages/30/manage?tab=marque');
  });

  it('hides the section for a member without pages and offers to change the photo', () => {
    const el = render(['MEMBER'], []);
    expect(el.textContent).not.toContain('Mes pages');
    expect(links(el).some(a => a.textContent?.includes('Changer la photo'))).toBeTrue();
  });
});
