import { TestBed } from '@angular/core/testing';
import { ApiLocation } from '../core/api-location.model';
import { UNRESOLVED_LABEL } from '../core/association.model';
import { LocationTagComponent } from './location-tag.component';

describe('LocationTagComponent (Note 3)', () => {
  const location = (needsVerification: boolean): ApiLocation => ({
    id: 14, name: 'Café Roma', city: 'Tunis', address: null, latitude: null, longitude: null, category: 'cafe',
    source: 'DIRECTORY', aliases: [], createdAt: '2026-11-08T15:33:13Z', needsVerification,
  });

  function render(l: ApiLocation, override: boolean | null = null): HTMLElement {
    const fixture = TestBed.createComponent(LocationTagComponent);
    fixture.componentRef.setInput('locationId', l.id);
    fixture.componentRef.setInput('location', l);
    fixture.componentRef.setInput('needsVerification', override);
    fixture.detectChanges();
    return fixture.nativeElement as HTMLElement;
  }

  it('shows the unresolved badge, without any number, for a low-trust place', () => {
    const el = render(location(true));
    expect(el.querySelector('.status-unresolved')?.textContent?.trim()).toBe(UNRESOLVED_LABEL);
    expect(el.textContent).not.toMatch(/\d+ ?%|\/ ?100/);
  });

  it('shows nothing extra for a trusted place', () => {
    expect(render(location(false)).querySelector('.status-unresolved')).toBeNull();
  });

  it("lets the page's own verdict for the post win over the Location's flag", () => {
    expect(render(location(false), true).querySelector('.status-unresolved')).not.toBeNull();
    expect(render(location(true), false).querySelector('.status-unresolved')).toBeNull();
  });
});
