import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { UserDirectoryService } from './user-directory.service';
import { PublicUser } from './auth.model';

describe('UserDirectoryService', () => {
  let service: UserDirectoryService;
  let http: HttpTestingController;
  const tick = () => new Promise<void>(resolve => queueMicrotask(resolve));

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(UserDirectoryService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('sends every id asked in the same tick in ONE request and answers each caller', async () => {
    const seen: Record<string, PublicUser | null> = {};
    service.get('a').subscribe(u => (seen['a'] = u));
    service.get('b').subscribe(u => (seen['b'] = u));
    service.get('a').subscribe(u => (seen['a2'] = u));
    await tick();

    const req = http.expectOne(r => r.url.endsWith('/api/v1/users/public'));
    expect(req.request.params.get('ids')).toBe('a,b');
    req.flush([{ id: 'a', displayName: 'Amel', avatarUrl: '/api/v1/media/x/file' }]);

    expect(seen['a']?.displayName).toBe('Amel');
    expect(seen['a2']?.displayName).toBe('Amel');
    expect(seen['b']).toBeNull();
  });

  it('keeps the answer for the visit, and invalidate() asks again', async () => {
    service.get('a').subscribe();
    await tick();
    http.expectOne(() => true).flush([]);

    service.get('a').subscribe();
    await tick();
    http.expectNone(() => true);

    service.invalidate('a');
    let again: PublicUser | null | undefined;
    service.get('a').subscribe(u => (again = u));
    await tick();
    http.expectOne(() => true).flush([{ id: 'a', displayName: 'Amel', avatarUrl: null }]);
    expect(again?.displayName).toBe('Amel');
  });

  it('answers null on failure and retries later', async () => {
    let answer: PublicUser | null | undefined;
    service.get('a').subscribe(u => (answer = u));
    await tick();
    http.expectOne(() => true).flush('boom', { status: 503, statusText: 'down' });
    expect(answer).toBeNull();

    service.get('a').subscribe();
    await tick();
    http.expectOne(() => true).flush([]);
  });

  it('asks nothing for an empty id', async () => {
    let answer: PublicUser | null | undefined;
    service.get('').subscribe(u => (answer = u));
    await tick();
    expect(answer).toBeNull();
    http.expectNone(() => true);
  });
});
