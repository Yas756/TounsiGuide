import { Component, inject, input, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { UiError } from '../../core/api-error.model';
import { ErrorBannerComponent } from '../../shared/error-banner.component';

@Component({
  selector: 'app-register-page',
  standalone: true,
  imports: [RouterLink, ErrorBannerComponent],
  templateUrl: './register.page.html',
})
export class RegisterPage implements OnInit {
  private readonly auth = inject(AuthService);

  readonly returnUrl = input<string | undefined>();

  readonly busy = signal(false);
  readonly error = signal<UiError | null>(null);

  ngOnInit(): void {
    void this.register();
  }

  async register(): Promise<void> {
    if (this.busy()) return;
    this.busy.set(true);
    this.error.set(null);
    try {
      await this.auth.register(this.returnUrl());
    } catch {
      this.error.set({
        status: 503,
        code: 'KEYCLOAK_UNAVAILABLE',
        message: 'Impossible de joindre le service d\'inscription Keycloak.',
        details: {},
      });
      this.busy.set(false);
    }
  }
}
