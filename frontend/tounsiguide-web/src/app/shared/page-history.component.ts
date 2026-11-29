import { Component, effect, inject, input, signal, untracked } from '@angular/core';
import { RouterLink } from '@angular/router';
import { BUSINESS_PAGE_SIZE, BusinessApiService } from '../core/business-api.service';
import { AUDIT_ACTION_LABEL, BusinessAuditEntry, businessErrorMessage } from '../core/business.model';
import { toUiError } from '../core/api-error.model';
import { relativeTime } from './format';

/**
 * History of a page for its members and administrators: the hide/unhide actions of the wall, or every action
 * (`all`: approval, information and branding changes, wall) in the representative dashboard.
 */
@Component({
  selector: 'app-page-history',
  standalone: true,
  imports: [RouterLink],
  template: `
    <section class="card wall-history" aria-labelledby="history-title">
      <h2 id="history-title">{{ title() }}</h2>
      @if (error(); as m) {
        <p class="field-error">{{ m }}</p>
      } @else {
        <ul class="wall-history-list">
          @for (h of entries(); track h.id) {
            <li class="small">
              <strong>{{ actionLabel[h.action] || h.action }}</strong>
              @if (h.postId) {
                · publication <a class="link" [routerLink]="['/posts', h.postId]">n°{{ h.postId }}</a>
              }
              <div class="muted">{{ h.actorName || 'Membre' }} · {{ ago(h.createdAt) }}</div>
              @if (h.reason) { <div>Motif : {{ h.reason }}</div> }
            </li>
          } @empty {
            <li class="muted small">{{ all() ? 'Aucune action enregistrée jusqu’ici.' : 'Aucune publication masquée jusqu’ici.' }}</li>
          }
        </ul>
      }
    </section>
  `,
})
export class PageHistoryComponent {
  private readonly api = inject(BusinessApiService);

  readonly pageId = input.required<number>();
  readonly all = input(false);
  readonly title = input('Historique du mur');

  readonly actionLabel: Record<string, string> = AUDIT_ACTION_LABEL;
  readonly ago = relativeTime;
  readonly entries = signal<BusinessAuditEntry[]>([]);
  readonly error = signal<string | null>(null);

  constructor() {
    effect(() => {
      this.pageId();
      this.all();
      untracked(() => this.reload());
    }, { allowSignalWrites: true });
  }

  reload(): void {
    this.error.set(null);
    this.api.history(this.pageId(), 0, BUSINESS_PAGE_SIZE, this.all()).subscribe({
      next: p => this.entries.set(p.items),
      error: err => this.error.set(businessErrorMessage(toUiError(err))),
    });
  }
}
