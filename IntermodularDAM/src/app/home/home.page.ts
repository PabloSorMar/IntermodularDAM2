import { DestroyRef, Component, inject, signal, type OnInit } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  IonBadge,
  IonButton,
  IonCard,
  IonCardContent,
  IonCardHeader,
  IonCardSubtitle,
  IonCardTitle,
  IonContent,
  IonHeader,
  IonSpinner,
  IonTitle,
  IonToolbar,
} from '@ionic/angular';

import { environment } from '../../environments/environment';
import type { ConnectionCheckResult } from '../core/models/database.types';
import { SupabaseService } from '../core/services/supabase.service';

@Component({
  selector: 'app-home',
  templateUrl: 'home.page.html',
  styleUrls: ['home.page.scss'],
  imports: [
    IonBadge,
    IonButton,
    IonCard,
    IonCardContent,
    IonCardHeader,
    IonCardSubtitle,
    IonCardTitle,
    IonContent,
    IonHeader,
    IonSpinner,
    IonTitle,
    IonToolbar,
  ],
})
export class HomePage implements OnInit {
  private readonly supabaseService = inject(SupabaseService);
  private readonly destroyRef = inject(DestroyRef);

  readonly apiBaseUrl = environment.apiBaseUrl;
  readonly supabaseUrl = this.supabaseService.projectUrl;
  readonly isChecking = signal(true);
  readonly connection = signal<ConnectionCheckResult | null>(null);

  ngOnInit(): void {
    this.verifyConnection();
  }

  verifyConnection(): void {
    this.isChecking.set(true);
    this.supabaseService
      .checkConnection()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((result) => {
        this.connection.set(result);
        this.isChecking.set(false);
      });
  }
}
