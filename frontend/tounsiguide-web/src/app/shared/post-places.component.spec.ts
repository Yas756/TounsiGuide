import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { PostPlacesComponent } from './post-places.component';
import { AssociationApiService } from '../core/association-api.service';
import { Association, AssociationStatus, UNRESOLVED_LABEL } from '../core/association.model';

describe('PostPlacesComponent', () => {
  // The public API no longer sends score nor evidence weights (Note 2).
  const association = (id: number, status: AssociationStatus, commentId: number | null = null): Association => ({
    id,
    postId: 1,
    location: { id, name: id === 1 ? 'Café Example' : 'Médina de Tunis', city: 'Tunis' },
    origin: id === 1 ? 'MEMBER' : 'MENTION',
    status,
    forced: false,
    needsVerification: false,
    analysis: null,
    evidence: [{ id: id * 10, type: id === 1 ? 'MEMBER_SUGGESTION' : 'TEXT_MENTION', direction: 'SUPPORT',
      actorName: null, commentId, note: "Mention found: 'Medina'", createdAt: '2026-11-15T10:00:00Z' }],
    createdAt: '2026-11-15T10:00:00Z',
  });

  let api: { clarify: jasmine.Spy };

  function render(list: Association[], postAuthorId: string | null = null, isAuthor = false): HTMLElement {
    api = { clarify: jasmine.createSpy('clarify').and.returnValue(of(list[0])) };
    TestBed.configureTestingModule({
      imports: [PostPlacesComponent],
      providers: [{ provide: AssociationApiService, useValue: api }],
    });
    const fixture = TestBed.createComponent(PostPlacesComponent);
    fixture.componentRef.setInput('associations', list);
    fixture.componentRef.setInput('postAuthorId', postAuthorId);
    fixture.componentRef.setInput('isAuthor', isAuthor);
    fixture.detectChanges();
    return fixture.nativeElement as HTMLElement;
  }

  it('says an administrator will review a disputed place, not the author', () => {
    const el = render([association(1, 'DISPUTED'), association(2, 'PROPOSED')]);

    expect(el.querySelector('.places-lead')?.textContent).toContain('Un administrateur va vérifier');
    expect(el.querySelector('.places-lead')?.textContent).not.toContain("en attente de l'auteur");
    expect(el.querySelector('.status-disputed')?.textContent?.trim()).toBe('Contesté');
  });

  it('shows an administrator decision without any trust number', () => {
    const validated = { ...association(1, 'CONFIRMED'), decidedBy: 'admin-1' };
    const el = render([validated], 'author-1');

    const lead = el.querySelector('.places-lead')!.textContent!;
    expect(lead).toContain('Validé par un administrateur');
    expect(lead).not.toContain('/ 100');
    expect(lead).not.toContain('Solidité');
    expect(el.querySelector('.score-admin')?.getAttribute('aria-label')).toBe('Validé par un administrateur');
  });

  it('never shows a confidence score, even if an old backend still sends one', () => {
    const byAuthor = { ...association(1, 'CONFIRMED'), score: 87, decidedBy: 'author-1' };
    const el = render([byAuthor], 'author-1');

    expect(el.textContent).not.toContain('confiance');
    expect(el.textContent).not.toContain('87');
    expect(el.querySelector('.score')).toBeNull();

    const forced = render2({ ...association(1, 'CONFIRMED'), forced: true, decidedBy: 'admin-1' });
    expect(forced.querySelector('.places-lead')!.textContent!.replace(/\s+/g, ' ')).toContain('Tunis · Fixé par un administrateur');
  });

  it('shows "Non résolu · À vérifier" on a place whose trust is too low, without a number', () => {
    const low = { ...association(2, 'PROPOSED'), needsVerification: true };
    const confirmedLow = { ...association(1, 'CONFIRMED'), needsVerification: true, decidedBy: 'author-1' };
    const el = render([confirmedLow, low], 'author-1');

    const badges = el.querySelectorAll('.status-unresolved');
    expect(badges.length).toBe(3); // the lead line + both list items
    expect(badges[0].textContent?.trim()).toBe(UNRESOLVED_LABEL);
    expect(el.textContent).not.toMatch(/\d+ ?\/ ?100/);
  });

  it('lists evidence without weights', () => {
    const el = render([association(1, 'PROPOSED', 5)]);

    expect(el.querySelector('.ev-sign')?.textContent?.trim()).toBe('+');
  });

  function render2(a: Association): HTMLElement {
    const fixture = TestBed.createComponent(PostPlacesComponent);
    fixture.componentRef.setInput('associations', [a]);
    fixture.componentRef.setInput('postAuthorId', 'author-1');
    fixture.detectChanges();
    return fixture.nativeElement as HTMLElement;
  }

  it('still waits for the author when places are only proposed', () => {
    const el = render([association(2, 'PROPOSED')]);

    expect(el.querySelector('.places-lead')?.textContent).toContain("1 proposition en attente de l'auteur");
  });

  it('labels a mention from the post text correctly and shows older notes in French', () => {
    const el = render([association(2, 'PROPOSED', null)]);

    expect(el.textContent).toContain('Détectée dans la publication');
    expect(el.textContent).not.toContain('Détectée dans un commentaire');
    expect(el.querySelector('.ev-note')?.textContent).toBe('Lieu cité : « Medina »');
  });

  it('lets the author ask the suggester for precision and says it went to the discussion', () => {
    const fixture = (() => {
      render([association(1, 'PROPOSED', 5)], 'author-1', true);
      return TestBed.createComponent(PostPlacesComponent);
    })();
    fixture.componentRef.setInput('associations', [association(1, 'PROPOSED', 5)]);
    fixture.componentRef.setInput('isAuthor', true);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;

    const ask = Array.from(el.querySelectorAll('button')).find(b => b.textContent?.includes('Demander une précision'))!;
    expect(ask).toBeTruthy();
    ask.click();
    fixture.detectChanges();
    expect(el.querySelector('form.note-form')).not.toBeNull();
    // The form's model and submit are driven through the component (template-driven forms are async in tests).
    const component = fixture.componentInstance as unknown as {
      note: { set(v: string): void };
      sendNote(a: unknown): void;
    };
    component.note.set('De quelle succursale parlez-vous ?');
    component.sendNote(association(1, 'PROPOSED', 5));
    fixture.detectChanges();

    expect(api.clarify).toHaveBeenCalledWith(1, 'De quelle succursale parlez-vous ?');
    expect(el.querySelector('.banner-info')?.textContent).toContain('publiée dans la discussion');
  });
});
