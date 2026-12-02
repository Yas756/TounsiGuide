import { Component, inject, signal, viewChild } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { ApiMedia } from '../../core/api-media.model';
import { toUiError } from '../../core/api-error.model';
import { UserDirectoryService } from '../../core/user-directory.service';
import { AvatarComponent } from '../../shared/avatar.component';
import { ImageUploadComponent } from '../../shared/image-upload.component';

@Component({
  selector: 'app-settings-page',
  standalone: true,
  imports: [RouterLink, AvatarComponent, ImageUploadComponent],
  template: `
    <a class="link back" routerLink="/account">← Retour à mon compte</a>
    <section class="settings-heading">
      <div>
        <p class="eyebrow">Votre espace</p>
        <h1>Paramètres</h1>
        <p class="settings-lead muted">Votre profil public et, bientôt, la sécurité et les notifications de votre compte.</p>
      </div>
    </section>

    <div class="settings-layout">
      <nav class="settings-nav" aria-label="Sections des paramètres">
        <span class="settings-nav-item active" aria-current="true">Profil</span>
        <span class="settings-nav-item">Sécurité</span>
        <span class="settings-nav-item">Notifications</span>
      </nav>
      <main class="settings-content">
        @if (auth.user(); as u) {
          <section class="card settings-card" id="profil" aria-labelledby="profile-title">
            <span class="card-kicker">Profil</span>
            <h2 id="profile-title">Photo de profil</h2>
            <p class="muted small">Elle apparaît à côté de votre nom : publications, commentaires, pages et en-tête du site. Tout le monde peut la voir.</p>
            <div class="settings-avatar-row">
              <app-avatar [name]="u.displayName" [userId]="u.id" size="xl" />
              <div class="settings-avatar-actions">
                <strong>{{ u.displayName }}</strong>
                <app-image-upload #upload purpose="AVATAR" shape="round" chooseText="Choisir une photo" emptyText="Aucune photo"
                                  [currentUrl]="u.avatarUrl" [disabled]="saving()"
                                  (uploaded)="save($event)" (removed)="removePicture()" />
                @if (saving()) { <span class="muted small" role="status">Enregistrement…</span> }
                @if (notice(); as n) { <span class="small settings-ok" role="status">{{ n }}</span> }
                @if (error(); as e) { <span class="field-error" role="alert">{{ e }}</span> }
              </div>
            </div>
          </section>
        }
        <section class="card settings-card">
          <span class="card-kicker">Bientôt</span>
          <div class="settings-preview-list">
            <div><span><strong>Sécurité du compte</strong><small class="muted">Mot de passe, sessions et connexion</small></span><span class="status status-proposed">Bientôt</span></div>
            <div><span><strong>Préférences de notification</strong><small class="muted">Choisir ce que vous souhaitez recevoir</small></span><span class="status status-proposed">Bientôt</span></div>
          </div>
        </section>
      </main>
    </div>
  `,
  styles: [`
    .settings-avatar-row { display: flex; gap: 1.25rem; align-items: flex-start; flex-wrap: wrap; margin-top: .75rem; }
    .settings-avatar-actions { display: grid; gap: .5rem; min-width: 0; }
    .settings-ok { color: var(--brand-ink); font-weight: 600; }
  `],
})
export class SettingsPage {
  readonly auth = inject(AuthService);
  private readonly directory = inject(UserDirectoryService);
  private readonly upload = viewChild<ImageUploadComponent>('upload');

  readonly saving = signal(false);
  readonly notice = signal<string | null>(null);
  readonly error = signal<string | null>(null);

  /** The picture is uploaded (purpose AVATAR): make it the profile picture. */
  save(media: ApiMedia): void {
    this.run(this.auth.setAvatar(media.id), 'Photo de profil enregistrée.');
  }

  removePicture(): void {
    if (!this.auth.user()?.avatarUrl) {
      this.upload()?.reset();
      return;
    }
    this.run(this.auth.removeAvatar(), 'Photo de profil retirée.');
  }

  private run(call: ReturnType<AuthService['setAvatar']>, done: string): void {
    this.saving.set(true);
    this.notice.set(null);
    this.error.set(null);
    call.subscribe({
      next: user => {
        this.saving.set(false);
        this.directory.invalidate(user.id);
        this.upload()?.reset();
        this.notice.set(done);
      },
      error: err => {
        this.saving.set(false);
        this.upload()?.reset();
        const e = toUiError(err);
        this.error.set(e.details['mediaId'] ?? (e.status === 401 ? 'Votre session a expiré. Reconnectez-vous.' : e.message));
      },
    });
  }
}
