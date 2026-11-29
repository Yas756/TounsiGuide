import { Component, effect, inject, input, signal } from '@angular/core';
import { LocationApiService } from '../core/location-api.service';
import { UnresolvedBadgeComponent } from './unresolved-badge.component';

/**
 * The "Unresolved" badge for a Location known only by its id (e.g. the official page of a place, whose data comes
 * from the Business Service). It reads the Location once; nothing is shown while loading, on error, or when the
 * place is trusted.
 */
@Component({
  selector: 'app-location-verification',
  standalone: true,
  imports: [UnresolvedBadgeComponent],
  template: `@if (unresolved()) { <app-unresolved-badge /> }`,
})
export class LocationVerificationComponent {
  private readonly api = inject(LocationApiService);

  readonly locationId = input<number | null>(null);
  protected readonly unresolved = signal(false);

  constructor() {
    effect(onCleanup => {
      const id = this.locationId();
      this.unresolved.set(false);
      if (id === null || id === undefined) return;
      const sub = this.api.byIds([id]).subscribe({
        next: found => this.unresolved.set(!!found.get(id)?.needsVerification),
        error: () => {},
      });
      onCleanup(() => sub.unsubscribe());
    }, { allowSignalWrites: true });
  }
}
