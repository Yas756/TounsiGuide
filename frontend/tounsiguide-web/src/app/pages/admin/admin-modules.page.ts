import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { ModuleApiService } from '../../core/module-api.service';
import {
  MODULE_DESCRIPTION_MAX,
  MODULE_NAME_MAX,
  MODULE_STATUS_LABEL,
  moduleErrorMessage,
  ModuleStatus,
  TopicModule,
  validateModuleForm,
} from '../../core/module.model';
import { toUiError } from '../../core/api-error.model';
import { Page } from '../../core/page.model';
import { relativeTime } from '../../shared/format';

/** The in-page confirmation currently open on a row. */
export type ModuleConfirm = { id: number; action: 'archive' | 'restore' | 'delete' };

/** Name, description and icon typed in the create or edit form. */
interface ModuleFormValue {
  name: string;
  description: string;
  icon: string;
}

const EMPTY_FORM: ModuleFormValue = { name: '', description: '', icon: '' };

/** Deleting is allowed for every status except APPROVED (archive first). */
export function canDeleteModule(m: TopicModule): boolean {
  return m.status !== 'APPROVED';
}

/**
 * S3-F05 (admin): the full module lifecycle. Proposals to approve or reject (with a reason); create a module directly
 * (approved at once); edit name, description and icon; archive an approved module and restore an archived one (both
 * after a short in-page confirmation); permanently delete a module that is not approved after typing its name
 * (its posts stay, without module). No window.confirm.
 */
@Component({
  selector: 'app-admin-modules',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <h2 class="sr-only">Modules thématiques</h2>
    <div class="feed-context-actions business-filter" role="group" aria-label="Filtrer les modules">
      @for (s of statuses; track s) {
        <button type="button" class="feed-filter" [class.active]="status() === s" (click)="setStatus(s)">{{ tabLabel[s] }}</button>
      }
      <button type="button" class="btn btn-primary btn-small module-create-toggle" (click)="toggleCreate()" [attr.aria-expanded]="creating()">
        {{ creating() ? 'Fermer' : 'Nouveau module' }}
      </button>
    </div>

    @if (creating()) {
      <form class="card admin-module-form module-create-form" (ngSubmit)="create()" novalidate aria-label="Créer un module">
        <p class="muted small">Un module créé par un administrateur est approuvé tout de suite.</p>
        <label class="field">
          <span class="label">Nom *</span>
          <input name="create-name" [maxlength]="nameMax" [ngModel]="createForm().name" (ngModelChange)="patchCreate('name', $event)" />
          @if (createErrors()['name']; as e) { <span class="field-error">{{ e }}</span> }
        </label>
        <label class="field">
          <span class="label">Description *</span>
          <textarea name="create-description" rows="2" [maxlength]="descriptionMax" [ngModel]="createForm().description" (ngModelChange)="patchCreate('description', $event)"></textarea>
          @if (createErrors()['description']; as e) { <span class="field-error">{{ e }}</span> }
        </label>
        <label class="field">
          <span class="label">Icône (emoji, facultatif)</span>
          <input name="create-icon" maxlength="16" [ngModel]="createForm().icon" (ngModelChange)="patchCreate('icon', $event)" />
          @if (createErrors()['icon']; as e) { <span class="field-error">{{ e }}</span> }
        </label>
        @if (createError(); as e) { <div class="banner banner-error" role="alert">{{ e }}</div> }
        <div class="actions">
          <button type="button" class="btn btn-ghost" (click)="toggleCreate()" [disabled]="createBusy()">Annuler</button>
          <button type="submit" class="btn btn-primary" [disabled]="createBusy()">Créer le module</button>
        </div>
      </form>
    }

    @if (notice(); as n) { <div class="banner banner-info" role="status">{{ n }}</div> }

    @if (loading()) {
      <div class="card skeleton" aria-busy="true"><div></div><div></div><div></div></div>
    } @else if (error()) {
      <div class="banner banner-error" role="alert">
        <strong>{{ error() }}</strong>
        <button type="button" class="btn btn-ghost" (click)="load(0)">Réessayer</button>
      </div>
    } @else { @if (page(); as p) {
      <ul class="business-request-list">
        @for (m of p.items; track m.id) {
          <li class="card business-request admin-module">
            <div class="business-request-head">
              <div>
                <strong><span aria-hidden="true">{{ m.icon || '◎' }}</span> {{ m.name }}</strong>
                <div class="muted small">/{{ m.slug }} · proposé par {{ m.proposedByName || 'Membre' }} · {{ ago(m.createdAt) }}
                  @if (m.status === 'APPROVED') { · {{ m.postCount }} publication(s) }</div>
              </div>
              <span class="status" [class.status-confirmed]="m.status === 'APPROVED'" [class.status-proposed]="m.status === 'PROPOSED'"
                    [class.status-disputed]="m.status === 'REJECTED'">{{ statusLabel[m.status] }}</span>
            </div>
            <p class="small">{{ m.description }}</p>
            @if (m.decisionReason) { <p class="muted small">Motif : {{ m.decisionReason }}</p> }
            @if (rowError()[m.id]; as e) { <div class="banner banner-error" role="alert">{{ e }}</div> }

            @if (rejectingId() === m.id) {
              <label class="field">
                <span class="label">Motif du refus * (envoyé au membre)</span>
                <textarea rows="2" maxlength="1000" [name]="'reason-' + m.id" [ngModel]="reason()" (ngModelChange)="reason.set($event)"></textarea>
                @if (reasonMissing()) { <span class="field-error">Le motif du refus est obligatoire.</span> }
              </label>
              <div class="actions">
                <button type="button" class="btn btn-ghost" (click)="rejectingId.set(null)" [disabled]="busyId() === m.id">Annuler</button>
                <button type="button" class="btn btn-danger" (click)="reject(m)" [disabled]="busyId() === m.id">Confirmer le refus</button>
              </div>
            } @else if (editingId() === m.id) {
              <form class="admin-module-form module-edit-form" (ngSubmit)="saveEdit(m)" novalidate [attr.aria-label]="'Modifier ' + m.name">
                <label class="field">
                  <span class="label">Nom *</span>
                  <input [name]="'edit-name-' + m.id" [maxlength]="nameMax" [ngModel]="editForm().name" (ngModelChange)="patchEdit('name', $event)" />
                  @if (editErrors()['name']; as e) { <span class="field-error">{{ e }}</span> }
                </label>
                <label class="field">
                  <span class="label">Description *</span>
                  <textarea [name]="'edit-description-' + m.id" rows="2" [maxlength]="descriptionMax" [ngModel]="editForm().description" (ngModelChange)="patchEdit('description', $event)"></textarea>
                  @if (editErrors()['description']; as e) { <span class="field-error">{{ e }}</span> }
                </label>
                <label class="field">
                  <span class="label">Icône (emoji, facultatif)</span>
                  <input [name]="'edit-icon-' + m.id" maxlength="16" [ngModel]="editForm().icon" (ngModelChange)="patchEdit('icon', $event)" />
                  @if (editErrors()['icon']; as e) { <span class="field-error">{{ e }}</span> }
                </label>
                @if (editForm().name.trim() !== m.name) {
                  <p class="muted small">Le lien du module suivra le nouveau nom ; les publications gardent le module.</p>
                }
                <div class="actions">
                  <button type="button" class="btn btn-ghost" (click)="editingId.set(null)" [disabled]="busyId() === m.id">Annuler</button>
                  <button type="submit" class="btn btn-primary" [disabled]="busyId() === m.id">Enregistrer</button>
                </div>
              </form>
            } @else if (confirming()?.id === m.id) {
              <div class="module-confirm" role="group" [attr.aria-label]="'Confirmation pour ' + m.name">
                @switch (confirming()?.action) {
                  @case ('archive') {
                    <p class="small">Archiver « {{ m.name }} » ? Il ne sera plus listé ni proposé dans les publications ; les publications restent.</p>
                    <div class="actions">
                      <button type="button" class="btn btn-ghost" (click)="cancelConfirm()" [disabled]="busyId() === m.id">Annuler</button>
                      <button type="button" class="btn btn-danger confirm-archive" (click)="archive(m)" [disabled]="busyId() === m.id">Confirmer l'archivage</button>
                    </div>
                  }
                  @case ('restore') {
                    <p class="small">Restaurer « {{ m.name }} » ? Il redevient visible et sélectionnable dans les publications.</p>
                    <div class="actions">
                      <button type="button" class="btn btn-ghost" (click)="cancelConfirm()" [disabled]="busyId() === m.id">Annuler</button>
                      <button type="button" class="btn btn-primary confirm-restore" (click)="restore(m)" [disabled]="busyId() === m.id">Confirmer la restauration</button>
                    </div>
                  }
                  @case ('delete') {
                    <p class="small"><strong>Suppression définitive</strong> de « {{ m.name }} ». Cette action est irréversible.
                      Les publications du module sont conservées et n'auront plus de module.</p>
                    <label class="field">
                      <span class="label">Tapez le nom du module pour confirmer : {{ m.name }}</span>
                      <input [name]="'delete-name-' + m.id" autocomplete="off" [ngModel]="deleteName()" (ngModelChange)="deleteName.set($event)" />
                    </label>
                    <div class="actions">
                      <button type="button" class="btn btn-ghost" (click)="cancelConfirm()" [disabled]="busyId() === m.id">Annuler</button>
                      <button type="button" class="btn btn-danger confirm-delete" (click)="remove(m)"
                              [disabled]="busyId() === m.id || !deleteNameMatches(m)">Supprimer définitivement</button>
                    </div>
                  }
                }
              </div>
            } @else {
              <div class="actions">
                @if (m.status === 'PROPOSED') {
                  <button type="button" class="btn btn-ghost" (click)="startReject(m)" [disabled]="busyId() === m.id">Refuser</button>
                  <button type="button" class="btn btn-primary" (click)="approve(m)" [disabled]="busyId() === m.id">Approuver</button>
                } @else if (m.status === 'APPROVED') {
                  <a class="btn btn-ghost" [routerLink]="['/modules', m.slug]">Voir</a>
                  <button type="button" class="btn btn-danger" (click)="askConfirm(m, 'archive')" [disabled]="busyId() === m.id">Archiver</button>
                } @else if (m.status === 'ARCHIVED') {
                  <button type="button" class="btn btn-primary" (click)="askConfirm(m, 'restore')" [disabled]="busyId() === m.id">Restaurer</button>
                }
                @if (m.status !== 'REJECTED') {
                  <button type="button" class="btn btn-ghost module-edit" (click)="startEdit(m)" [disabled]="busyId() === m.id">Modifier</button>
                }
                @if (canDelete(m)) {
                  <button type="button" class="btn btn-danger module-delete" (click)="askConfirm(m, 'delete')" [disabled]="busyId() === m.id">Supprimer</button>
                }
              </div>
            }
          </li>
        } @empty {
          <li class="card empty">{{ emptyLabel[status()] }}</li>
        }
      </ul>
      @if (p.totalPages > 1) {
        <nav class="pager" aria-label="Pages">
          <button type="button" class="btn btn-ghost btn-small" [disabled]="p.page === 0" (click)="load(p.page - 1)">Précédent</button>
          <span class="muted small">Page {{ p.page + 1 }} / {{ p.totalPages }}</span>
          <button type="button" class="btn btn-ghost btn-small" [disabled]="p.page + 1 >= p.totalPages" (click)="load(p.page + 1)">Suivant</button>
        </nav>
      }
    } }
  `,
})
export class AdminModulesPage implements OnInit {
  private readonly api = inject(ModuleApiService);

  readonly statuses: ModuleStatus[] = ['PROPOSED', 'APPROVED', 'ARCHIVED', 'REJECTED'];
  readonly tabLabel: Record<ModuleStatus, string> = { PROPOSED: 'Proposés', APPROVED: 'Approuvés', ARCHIVED: 'Archivés', REJECTED: 'Refusés' };
  readonly emptyLabel: Record<ModuleStatus, string> = {
    PROPOSED: 'Aucune proposition en attente.',
    APPROVED: 'Aucun module approuvé.',
    ARCHIVED: 'Aucun module archivé.',
    REJECTED: 'Aucun module refusé.',
  };
  readonly statusLabel = MODULE_STATUS_LABEL;
  readonly ago = relativeTime;
  readonly nameMax = MODULE_NAME_MAX;
  readonly descriptionMax = MODULE_DESCRIPTION_MAX;
  readonly canDelete = canDeleteModule;

  readonly status = signal<ModuleStatus>('PROPOSED');
  readonly page = signal<Page<TopicModule> | null>(null);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly notice = signal<string | null>(null);
  readonly busyId = signal<number | null>(null);
  readonly rowError = signal<Record<number, string>>({});
  readonly rejectingId = signal<number | null>(null);
  readonly reason = signal('');
  readonly reasonMissing = signal(false);

  readonly confirming = signal<ModuleConfirm | null>(null);
  readonly deleteName = signal('');

  readonly editingId = signal<number | null>(null);
  readonly editForm = signal<ModuleFormValue>(EMPTY_FORM);
  readonly editErrors = signal<Record<string, string>>({});

  readonly creating = signal(false);
  readonly createForm = signal<ModuleFormValue>(EMPTY_FORM);
  readonly createErrors = signal<Record<string, string>>({});
  readonly createError = signal<string | null>(null);
  readonly createBusy = signal(false);

  ngOnInit(): void {
    this.load(0);
  }

  setStatus(status: ModuleStatus): void {
    this.status.set(status);
    this.notice.set(null);
    this.closeRowPanels();
    this.load(0);
  }

  load(pageIndex: number): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.queue(this.status(), pageIndex).subscribe({
      next: p => {
        this.page.set(p);
        this.loading.set(false);
      },
      error: err => {
        this.error.set(moduleErrorMessage(toUiError(err)));
        this.loading.set(false);
      },
    });
  }

  // ----- proposals

  approve(m: TopicModule): void {
    this.run(m, this.api.approve(m.id), `Module « ${m.name} » approuvé : il est visible et sélectionnable dans les publications.`);
  }

  startReject(m: TopicModule): void {
    this.closeRowPanels();
    this.rejectingId.set(m.id);
    this.reason.set('');
    this.reasonMissing.set(false);
  }

  reject(m: TopicModule): void {
    const reason = this.reason().trim();
    if (!reason) {
      this.reasonMissing.set(true);
      return;
    }
    this.run(m, this.api.reject(m.id, reason), `Module « ${m.name} » refusé. Le membre verra le motif.`);
  }

  // ----- archive / restore / delete (in-page confirmation)

  askConfirm(m: TopicModule, action: ModuleConfirm['action']): void {
    this.closeRowPanels();
    this.deleteName.set('');
    this.confirming.set({ id: m.id, action });
  }

  cancelConfirm(): void {
    this.confirming.set(null);
    this.deleteName.set('');
  }

  archive(m: TopicModule): void {
    if (!this.isConfirmed(m, 'archive')) return;
    this.run(m, this.api.archive(m.id), `Module « ${m.name} » archivé.`);
  }

  restore(m: TopicModule): void {
    if (!this.isConfirmed(m, 'restore')) return;
    this.run(m, this.api.restore(m.id), `Module « ${m.name} » restauré : il est de nouveau visible.`);
  }

  /** The typed name must match the module name exactly (spaces around are ignored). */
  deleteNameMatches(m: TopicModule): boolean {
    return this.deleteName().trim() === m.name;
  }

  remove(m: TopicModule): void {
    if (!this.isConfirmed(m, 'delete') || !this.deleteNameMatches(m) || !canDeleteModule(m)) return;
    this.run(m, this.api.remove(m.id), `Module « ${m.name} » supprimé définitivement. Ses publications sont conservées, sans module.`);
  }

  // ----- edit

  startEdit(m: TopicModule): void {
    this.closeRowPanels();
    this.editingId.set(m.id);
    this.editForm.set({ name: m.name, description: m.description, icon: m.icon ?? '' });
    this.editErrors.set({});
  }

  patchEdit(field: keyof ModuleFormValue, value: string): void {
    this.editForm.update(f => ({ ...f, [field]: value }));
  }

  saveEdit(m: TopicModule): void {
    const errors = validateModuleForm(this.editForm());
    this.editErrors.set(errors);
    if (Object.keys(errors).length) return;
    if (this.busyId() !== null) return;
    this.busyId.set(m.id);
    this.notice.set(null);
    this.clearRowError(m.id);
    this.api.update(m.id, this.body(this.editForm())).subscribe({
      next: updated => {
        this.busyId.set(null);
        this.editingId.set(null);
        this.notice.set(`Module « ${updated.name} » modifié.`);
        this.page.update(p => p && { ...p, items: p.items.map(x => (x.id === m.id ? updated : x)) });
      },
      error: err => {
        this.busyId.set(null);
        this.rowError.update(errors => ({ ...errors, [m.id]: moduleErrorMessage(toUiError(err)) }));
      },
    });
  }

  // ----- create

  toggleCreate(): void {
    this.creating.update(open => !open);
    this.createForm.set(EMPTY_FORM);
    this.createErrors.set({});
    this.createError.set(null);
  }

  patchCreate(field: keyof ModuleFormValue, value: string): void {
    this.createForm.update(f => ({ ...f, [field]: value }));
  }

  create(): void {
    const errors = validateModuleForm(this.createForm());
    this.createErrors.set(errors);
    if (Object.keys(errors).length || this.createBusy()) return;
    this.createBusy.set(true);
    this.createError.set(null);
    this.api.create(this.body(this.createForm())).subscribe({
      next: created => {
        this.createBusy.set(false);
        this.creating.set(false);
        this.createForm.set(EMPTY_FORM);
        this.notice.set(`Module « ${created.name} » créé et approuvé.`);
        if (this.status() === 'APPROVED') this.load(0);
      },
      error: err => {
        this.createBusy.set(false);
        this.createError.set(moduleErrorMessage(toUiError(err)));
      },
    });
  }

  // ----- helpers

  private body(form: ModuleFormValue) {
    return { name: form.name.trim(), description: form.description.trim(), icon: form.icon.trim() || null };
  }

  private isConfirmed(m: TopicModule, action: ModuleConfirm['action']): boolean {
    const c = this.confirming();
    return c !== null && c.id === m.id && c.action === action;
  }

  private closeRowPanels(): void {
    this.rejectingId.set(null);
    this.editingId.set(null);
    this.confirming.set(null);
    this.deleteName.set('');
  }

  private clearRowError(id: number): void {
    this.rowError.update(errors => {
      const { [id]: _, ...rest } = errors;
      return rest;
    });
  }

  private run(m: TopicModule, call: Observable<unknown>, message: string): void {
    if (this.busyId() !== null) return;
    this.busyId.set(m.id);
    this.notice.set(null);
    this.reasonMissing.set(false);
    this.clearRowError(m.id);
    call.subscribe({
      next: () => {
        this.busyId.set(null);
        this.closeRowPanels();
        this.notice.set(message);
        // The module changed status (or is gone): it leaves this tab.
        this.page.update(p => p && { ...p, items: p.items.filter(x => x.id !== m.id), totalElements: p.totalElements - 1 });
      },
      error: err => {
        this.busyId.set(null);
        this.rowError.update(errors => ({ ...errors, [m.id]: moduleErrorMessage(toUiError(err)) }));
      },
    });
  }
}
