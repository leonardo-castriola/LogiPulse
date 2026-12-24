import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { forkJoin } from 'rxjs';
import { environment } from '../../environments/environment';

export type SystemStatus = 'warming' | 'ready' | 'offline';

@Injectable({ providedIn: 'root' })
export class SystemStatusService {
  private readonly http = inject(HttpClient);
  private readonly gatewayUrl = environment.apiGatewayUrl;
  private readonly maxTentativas = 30;
  private readonly intervaloMs = 3000;

  private timerId: ReturnType<typeof setTimeout> | null = null;
  private tentativas = 0;

  readonly status = signal<SystemStatus>('warming');

  iniciarWarmUp(): void {
    this.parar();
    this.tentativas = 0;
    this.status.set('warming');
    this.verificar();
  }

  parar(): void {
    if (this.timerId !== null) {
      clearTimeout(this.timerId);
      this.timerId = null;
    }
  }

  private verificar(): void {
    this.tentativas++;

    forkJoin([
      this.http.get(`${this.gatewayUrl}/actuator/health`),
      this.http.get(`${this.gatewayUrl}/api/v1/remessas`),
      this.http.get(`${this.gatewayUrl}/api/v1/alertas-sla`),
    ]).subscribe({
      next: () => {
        this.status.set('ready');
        this.parar();
      },
      error: () => {
        if (this.tentativas < this.maxTentativas) {
          this.status.set('warming');
          this.timerId = setTimeout(() => this.verificar(), this.intervaloMs);
        } else {
          this.status.set('offline');
          this.parar();
        }
      },
    });
  }
}
