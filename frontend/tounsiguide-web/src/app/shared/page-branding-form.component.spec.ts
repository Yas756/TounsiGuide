import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { of, throwError } from 'rxjs';
import { brandingFormOf, PageBrandingFormComponent, toBrandingRequest } from './page-branding-form.component';
import { BusinessApiService } from '../core/business-api.service';
import { MediaApiService } from '../core/media-api.service';
import { BusinessPage, readableTextColor, validateBranding } from '../core/business.model';

describe('PageBrandingFormComponent', () => {
  const LOGO = '11111111-2222-3333-4444-555555555555';
  const page: BusinessPage = {
    id: 30, locationId: 14, location: null, name: 'Café des Délices', description: null, openingHours: null, phone: null,
    email: null, website: null, address: null, status: 'ACTIVE', verifiedAt: null, createdAt: '', updatedAt: '',
    member: true, memberRole: 'OWNER', logoUrl: `/api/v1/media/${LOGO}/file`, themeColor: '#1A7F5A', tagline: 'Thé à la menthe',
  };
  let api: jasmine.SpyObj<BusinessApiService>;
  let fixture: ComponentFixture<PageBrandingFormComponent>;

  beforeEach(() => {
    api = jasmine.createSpyObj<BusinessApiService>('BusinessApiService', ['updateBranding']);
    TestBed.configureTestingModule({
      imports: [PageBrandingFormComponent],
      providers: [{ provide: BusinessApiService, useValue: api }, { provide: MediaApiService, useValue: {} }],
    });
    fixture = TestBed.createComponent(PageBrandingFormComponent);
    fixture.componentRef.setInput('page', page);
    fixture.detectChanges();
  });

  it('starts from the saved branding (media id read from the url) and shows a live preview', () => {
    expect(brandingFormOf(page).logoMediaId).toBe(LOGO);
    fixture.componentInstance.set('tagline', 'Nouveau slogan');
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).querySelector('.branding-preview')?.textContent).toContain('Nouveau slogan');
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('14 / 160');
  });

  it('validates colours and tagline length, and never calls the server with errors', () => {
    expect(validateBranding({ ...toBrandingRequest(brandingFormOf(page)), themeColor: 'red' })['themeColor']).toContain('#RRGGBB');
    fixture.componentInstance.set('themeColor', 'rouge');
    fixture.componentInstance.save();
    expect(api.updateBranding).not.toHaveBeenCalled();
    expect(fixture.componentInstance.errors()['themeColor']).toBeTruthy();
  });

  it('sends the whole branding, cleared fields as null, and emits the saved page', () => {
    api.updateBranding.and.returnValue(of({ ...page, logoUrl: null }));
    const saved: BusinessPage[] = [];
    fixture.componentInstance.saved.subscribe(p => saved.push(p));

    fixture.componentInstance.clearImage('logo');
    fixture.componentInstance.set('tagline', '  ');
    fixture.componentInstance.save();

    expect(api.updateBranding).toHaveBeenCalledWith(30, {
      logoMediaId: null, coverMediaId: null, backgroundMediaId: null, themeColor: '#1A7F5A', backgroundColor: null, tagline: null,
    });
    expect(saved.length).toBe(1);
  });

  it('explains a 403', () => {
    api.updateBranding.and.returnValue(throwError(() => new HttpErrorResponse({ status: 403, error: { status: 403, code: 'FORBIDDEN', message: 'x', path: '', timestamp: '' } })));
    fixture.componentInstance.save();
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Seuls les représentants de la page et les administrateurs');
  });

  it('picks a readable text colour for the theme', () => {
    expect(readableTextColor('#FFFFFF')).toBe('#1a1a1a');
    expect(readableTextColor('#1A1A6E')).toBe('#ffffff');
  });
});
