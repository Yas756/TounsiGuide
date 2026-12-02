import { HttpClient } from '@angular/common/http';
import { computed, inject, Injectable, InjectionToken, signal } from '@angular/core';
import { Router } from '@angular/router';
import Keycloak from 'keycloak-js';
import { finalize, firstValueFrom, from, Observable, shareReplay, tap, throwError } from 'rxjs';
import { environment } from '../../environments/environment';
import { AuthUser, Role } from './auth.model';

/**
 * Routes of the Identity Service as exposed by the Gateway (see AUTH_CONTRACT.md).
 * Authentication itself (login, registration, refresh, logout) is handled by Keycloak (OIDC + PKCE).
 */
export const AUTH_PATH = '/api/v1/auth';
export const USERS_PATH = '/api/v1/users';

export type KeycloakLike = Pick<
  Keycloak,
  'init' | 'login' | 'register' | 'logout' | 'updateToken' | 'authenticated' | 'token' | 'refreshToken' | 'tokenParsed'
>;

export const KEYCLOAK_FACTORY = new InjectionToken<() => KeycloakLike>('KEYCLOAK_FACTORY', {
  providedIn: 'root',
  factory: () => () =>
    new Keycloak({
      url: environment.keycloak.url,
      realm: environment.keycloak.realm,
      clientId: environment.keycloak.clientId,
    }),
});

interface KeycloakTokenClaims {
  sub?: string;
  email?: string;
  name?: string;
  preferred_username?: string;
  roles?: string[];
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly keycloakFactory = inject(KEYCLOAK_FACTORY);
  private readonly usersUrl = `${environment.apiBaseUrl}${USERS_PATH}`;

  private keycloakInstance: KeycloakLike | null = null;
  private readonly accessTokenSignal = signal<string | null>(null);
  private readonly userSignal = signal<AuthUser | null>(null);
  private refreshInFlight$: Observable<string> | null = null;

  readonly user = this.userSignal.asReadonly();
  readonly isLoggedIn = computed(() => this.accessTokenSignal() !== null && this.userSignal() !== null);
  readonly isAdmin = computed(() => this.hasRole('ADMIN'));

  accessToken(): string | null {
    return this.accessTokenSignal();
  }

  hasRefreshToken(): boolean {
    return Boolean(this.keycloakInstance?.refreshToken);
  }

  hasRole(role: Role): boolean {
    return this.userSignal()?.roles.includes(role) ?? false;
  }

  /** UI hint only: the backend decides who may edit or delete (403). */
  isOwner(authorId: string | null | undefined): boolean {
    const user = this.userSignal();
    return !!user && !!authorId && user.id === authorId;
  }

  /** Redirects to Keycloak login (OIDC Authorization Code + PKCE, French locale). */
  login(returnUrl?: string): Promise<void> {
    return this.getKeycloak().login({
      redirectUri: this.buildRedirectUri(returnUrl),
      locale: 'fr',
    });
  }

  /** Redirects to Keycloak registration (OIDC Authorization Code + PKCE, French locale). */
  register(returnUrl?: string): Promise<void> {
    return this.getKeycloak().register({
      redirectUri: this.buildRedirectUri(returnUrl),
      locale: 'fr',
    });
  }

  /**
   * Refreshes the Keycloak access token via the OIDC token endpoint.
   * Concurrent 401 callers share a single in-flight refresh.
   */
  refresh(): Observable<string> {
    const kc = this.getKeycloak();
    if (!kc.refreshToken) return throwError(() => new Error('NO_REFRESH_TOKEN'));
    if (!this.refreshInFlight$) {
      this.refreshInFlight$ = from(
        kc.updateToken(-1).then(() => {
          if (!kc.token) throw new Error('NO_ACCESS_TOKEN');
          this.accessTokenSignal.set(kc.token);
          return kc.token;
        }),
      ).pipe(
        finalize(() => (this.refreshInFlight$ = null)),
        shareReplay({ bufferSize: 1, refCount: false }),
      );
    }
    return this.refreshInFlight$;
  }

  /**
   * Called once at startup (APP_INITIALIZER): completes any OIDC callback or silent SSO check,
   * then loads/provisions the user profile from identity-service.
   */
  async restoreSession(): Promise<void> {
    try {
      const kc = this.getKeycloak();
      const authenticated = await kc.init({
        onLoad: 'check-sso',
        pkceMethod: 'S256',
        checkLoginIframe: false,
      });
      if (!authenticated || !kc.token) {
        this.endSession();
        return;
      }
      this.applyKeycloakSession(kc);
      try {
        await firstValueFrom(this.loadProfile());
      } catch {
        // Keep token-derived user if identity-service is temporarily unreachable.
      }
    } catch {
      // Keycloak unreachable (e.g. offline or unit test): stay anonymous.
      this.endSession();
    }
  }

  /** Full profile of the caller, for example after a role change. */
  loadProfile(): Observable<AuthUser> {
    return this.http.get<AuthUser>(`${this.usersUrl}/me`).pipe(tap(user => this.userSignal.set(user)));
  }

  /** Replaces the user kept in memory (for example after a profile change answered with the new UserResponse). */
  setUser(user: AuthUser): void {
    if (this.userSignal()) this.userSignal.set(user);
  }

  /** Sets the profile picture (id of a media uploaded with purpose AVATAR); the session user is updated. */
  setAvatar(mediaId: string): Observable<AuthUser> {
    return this.http.put<AuthUser>(`${this.usersUrl}/me/avatar`, { mediaId }).pipe(tap(user => this.setUser(user)));
  }

  /** Removes the profile picture (the initials are shown again). */
  removeAvatar(): Observable<AuthUser> {
    return this.http.delete<AuthUser>(`${this.usersUrl}/me/avatar`).pipe(tap(user => this.setUser(user)));
  }

  /** Ends the local session and redirects to Keycloak logout when an SSO session is active. */
  logout(redirectTo: string | null = '/'): void {
    const kc = this.getKeycloak();
    const wasAuthenticated = Boolean(kc.authenticated || kc.token || kc.refreshToken);
    this.endSession();
    if (wasAuthenticated) {
      void kc.logout({ redirectUri: this.buildRedirectUri(redirectTo ?? '/') });
      return;
    }
    if (redirectTo) this.router.navigateByUrl(redirectTo);
  }

  /** Clears the local session without calling Keycloak. */
  endSession(): void {
    this.accessTokenSignal.set(null);
    this.userSignal.set(null);
  }

  private getKeycloak(): KeycloakLike {
    if (!this.keycloakInstance) {
      this.keycloakInstance = this.keycloakFactory();
    }
    return this.keycloakInstance;
  }

  private buildRedirectUri(returnUrl?: string): string {
    const safePath = returnUrl && returnUrl.startsWith('/') && !returnUrl.startsWith('//') ? returnUrl : '/';
    return `${window.location.origin}${safePath}`;
  }

  private applyKeycloakSession(kc: KeycloakLike): void {
    const claims = (kc.tokenParsed ?? {}) as KeycloakTokenClaims;
    const roles = Array.isArray(claims.roles)
      ? claims.roles.filter((r): r is Role => r === 'MEMBER' || r === 'ADMIN' || r === 'BUSINESS_REP')
      : [];
    const user: AuthUser = {
      id: claims.sub ?? '',
      email: claims.email ?? '',
      displayName: claims.name || claims.preferred_username || claims.email || 'Membre',
      roles: roles.length > 0 ? roles : ['MEMBER'],
      createdAt: '',
      avatarUrl: null,
    };
    this.accessTokenSignal.set(kc.token ?? null);
    this.userSignal.set(user);
  }
}
