import { Component, OnDestroy, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { SystemStatusService } from './services/system-status.service';

@Component({
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  selector: 'app-root',
  styleUrl: './app.scss',
  templateUrl: './app.html',
})
export class App implements OnInit, OnDestroy {
  private readonly statusService = inject(SystemStatusService);

  protected readonly title = signal('LogiPulse');
  protected readonly systemStatus = this.statusService.status;

  protected readonly statusLabel = computed(() => {
    switch (this.systemStatus()) {
      case 'ready':
        return 'Sistema Pronto';
      case 'offline':
        return 'Indisponível';
      default:
        return 'Acordando serviços...';
    }
  });

  ngOnInit(): void {
    this.statusService.iniciarWarmUp();
  }

  ngOnDestroy(): void {
    this.statusService.parar();
  }

  protected tentarNovamente(): void {
    if (this.systemStatus() === 'offline') {
      this.statusService.iniciarWarmUp();
    }
  }
}
