import { Component, inject, input, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { UiError } from '../../core/api-error.model';
import { ErrorBannerComponent } from '../../shared/error-banner.component';

@Component({
  selector: 'app-login-page',
  standalone: true,
  imports: [RouterLink, ErrorBannerComponent],
  templateUrl: './login.page.html',
})
export class LoginPage implements OnInit {
  private readonly auth = inject(AuthService);

  /** Query parameters, bound by withComponentInputBinding(). */
  readonly returnUrl = input<string | undefined>();
  readonly expired = input<string | undefined>();

  readonly busy = signal(false);
  readonly error = signal<UiError | null>(null);

  ngOnInit(): void {
    void this.connect();
  }

  async connect(): Promise<void> {
    if (this.busy()) return;
    this.busy.set(true);
    this.error.set(null);
    try {
      await this.auth.login(this.returnUrl());
    } catch {
      this.error.set({
        status: 503,
        code: 'KEYCLOAK_UNAVAILABLE',
        message: 'Impossible de joindre le service de connexion Keycloak.',
        details: {},
      });
      this.busy.set(false);
    }
  }
}
