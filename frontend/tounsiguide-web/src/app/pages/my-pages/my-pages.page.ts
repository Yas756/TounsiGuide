import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { catchError, forkJoin, of } from 'rxjs';
import { BusinessApiService } from '../../core/business-api.service';
import { BusinessPage, businessErrorMessage, PageStats } from '../../core/business.model';
import { toUiError } from '../../core/api-error.model';
import { MyPageCardComponent } from '../../shared/my-page-card.component';

/** « Tableau de bord représentant »: every page of the caller with its key figures and direct shortcuts. */
@Component({
  selector: 'app-my-pages-page',
  standalone: true,
  imports: [RouterLink, MyPageCardComponent],
  template: `
    <header class="page-head">
      <p class="eyebrow">Représentant</p>
      <h1>Tableau de bord représentant</h1>
      <p class="muted">Vos pages officielles, leurs chiffres clés et un accès direct à chaque action.</p>
    </header>

    @if (loading()) {
      <div class="card skeleton" aria-busy="true"><div></div><div></div><div></div></div>
    } @else if (error()) {
      <div class="banner banner-error" role="alert">
        <strong>{{ error() }}</strong>
        <button type="button" class="btn btn-ghost" (click)="load()">Réessayer</button>
      </div>
    } @else {
      <div class="my-pages-grid">
        @for (p of pages(); track p.id) {
          <app-my-page-card [page]="p" [stats]="stats()[p.id] ?? null" />
        } @empty {
          <div class="card empty">
            <p><strong>Vous ne gérez encore aucune page officielle.</strong></p>
            <p class="muted small">Demandez la page de votre établissement : un Admin la vérifie puis vous en devenez le représentant.</p>
            <a class="btn btn-primary" routerLink="/business/requests">Demander une page</a>
          </div>
        }
      </div>
    }
  `,
  styles: [`.my-pages-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(min(100%, 420px), 1fr)); gap: 1rem; }`],
})
export class MyPagesPage implements OnInit {
  private readonly api = inject(BusinessApiService);

  readonly pages = signal<BusinessPage[]>([]);
  readonly stats = signal<Record<number, PageStats | null>>({});
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.mine().subscribe({
      next: pages => {
        this.pages.set(pages);
        this.loading.set(false);
        if (!pages.length) return;
        // Figures are a bonus: a failed one only leaves its card without them.
        forkJoin(pages.map(p => this.api.stats(p.id).pipe(catchError(() => of(null))))).subscribe(all => {
          const byId: Record<number, PageStats | null> = {};
          pages.forEach((p, i) => (byId[p.id] = all[i]));
          this.stats.set(byId);
        });
      },
      error: err => {
        this.error.set(businessErrorMessage(toUiError(err)));
        this.loading.set(false);
      },
    });
  }
}
