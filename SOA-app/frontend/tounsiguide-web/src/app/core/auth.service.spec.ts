import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { AuthService, KEYCLOAK_FACTORY, KeycloakLike, USERS_PATH } from './auth.service';
import { environment } from '../../environments/environment';

describe('AuthService (Keycloak OIDC)', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;
  let kc: jasmine.SpyObj<KeycloakLike>;

  beforeEach(() => {
    kc = jasmine.createSpyObj<KeycloakLike>('Keycloak', ['init', 'login', 'register', 'logout', 'updateToken']);
    kc.authenticated = false;
    kc.token = undefined;
    kc.refreshToken = undefined;
    kc.tokenParsed = undefined;
    kc.login.and.resolveTo();
    kc.register.and.resolveTo();
    kc.logout.and.resolveTo();

    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: KEYCLOAK_FACTORY, useValue: () => kc },
      ],
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('restores session via PKCE check-sso and loads profile from identity-service', async () => {
    kc.init.and.callFake(async () => {
      kc.authenticated = true;
      kc.token = 'kc-jwt-token';
      kc.refreshToken = 'kc-refresh-token';
      kc.tokenParsed = {
        sub: 'user-1',
        email: 'sarra@tounsiguide.test',
        name: 'Sarra Ben Ali',
        roles: ['MEMBER', 'BUSINESS_REP'],
      };
      return true;
    });

    const restorePromise = service.restoreSession();
    // Allow kc.init microtask to resolve so /users/me HTTP request is issued
    await Promise.resolve();
    const req = httpMock.expectOne(`${environment.apiBaseUrl}${USERS_PATH}/me`);
    expect(req.request.method).toBe('GET');
    req.flush({
      id: 'user-1',
      email: 'sarra@tounsiguide.test',
      displayName: 'Sarra Ben Ali',
      roles: ['MEMBER', 'BUSINESS_REP'],
      createdAt: '2026-01-01T00:00:00Z',
      avatarUrl: null,
    });
    await restorePromise;

    expect(kc.init).toHaveBeenCalledWith({
      onLoad: 'check-sso',
      pkceMethod: 'S256',
      checkLoginIframe: false,
    });
    expect(service.isLoggedIn()).toBeTrue();
    expect(service.accessToken()).toBe('kc-jwt-token');
    expect(service.hasRole('BUSINESS_REP')).toBeTrue();
    expect(service.user()?.displayName).toBe('Sarra Ben Ali');
  });

  it('stays anonymous when Keycloak is unreachable during restoreSession', async () => {
    kc.init.and.rejectWith(new Error('Network error'));
    await service.restoreSession();
    expect(service.isLoggedIn()).toBeFalse();
    expect(service.accessToken()).toBeNull();
  });

  it('redirects login and register to Keycloak with French locale and safe returnUrl', async () => {
    await service.login('/create-post');
    expect(kc.login).toHaveBeenCalledWith({
      redirectUri: `${window.location.origin}/create-post`,
      locale: 'fr',
    });

    await service.register('//evil.example');
    expect(kc.register).toHaveBeenCalledWith({
      redirectUri: `${window.location.origin}/`,
      locale: 'fr',
    });
  });

  it('refreshes token via Keycloak updateToken and updates accessToken', async () => {
    kc.refreshToken = 'refresh-1';
    kc.updateToken.and.callFake(async () => {
      kc.token = 'refreshed-jwt';
      return true;
    });

    const token = await firstValueFrom(service.refresh());
    expect(token).toBe('refreshed-jwt');
    expect(service.accessToken()).toBe('refreshed-jwt');
  });

  it('calls Keycloak logout with post-logout redirect when authenticated', () => {
    kc.authenticated = true;
    kc.token = 'kc-jwt';
    service.logout('/feed');
    expect(service.isLoggedIn()).toBeFalse();
    expect(kc.logout).toHaveBeenCalledWith({
      redirectUri: `${window.location.origin}/feed`,
    });
  });
});
