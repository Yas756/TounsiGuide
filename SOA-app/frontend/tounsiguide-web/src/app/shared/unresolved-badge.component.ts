import { Component } from '@angular/core';
import { UNRESOLVED_HINT, UNRESOLVED_LABEL } from '../core/association.model';

/**
 * "Non résolu · À vérifier" (Note 3): the place's trust is below the threshold. Never shows a number; the score stays
 * on the server (and on the Admin pages).
 */
@Component({
  selector: 'app-unresolved-badge',
  standalone: true,
  template: `<span class="status status-unresolved" [title]="hint" role="status">{{ label }}</span>`,
})
export class UnresolvedBadgeComponent {
  protected readonly label = UNRESOLVED_LABEL;
  protected readonly hint = UNRESOLVED_HINT;
}
