import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { LoginPage } from './login.page';
import { AuthService } from '../../core/auth.service';

describe('LoginPage', () => {
  let login: jasmine.Spy;

  function create(returnUrl?: string) {
    login = jasmine.createSpy('login').and.resolveTo();
    TestBed.configureTestingModule({
      imports: [LoginPage],
      providers: [provideRouter([]), { provide: AuthService, useValue: { login } }],
    });
    const fixture = TestBed.createComponent(LoginPage);
    if (returnUrl) fixture.componentRef.setInput('returnUrl', returnUrl);
    fixture.detectChanges();
    return fixture;
  }

  it('redirects to Keycloak login on init with the returnUrl', () => {
    create('/create-post');
    expect(login).toHaveBeenCalledWith('/create-post');
  });

  it('shows an error banner when Keycloak is unreachable', async () => {
    const fixture = create();
    login.calls.reset();
    login.and.rejectWith(new Error('Network error'));
    const page = fixture.componentInstance;
    page.busy.set(false);

    await page.connect();
    fixture.detectChanges();

    expect(page.error()?.code).toBe('KEYCLOAK_UNAVAILABLE');
    expect(page.busy()).toBeFalse();
  });
});
