import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AlertaSlaService } from '../services/alerta-sla.service';
import { AlertaSla } from '../models/alerta-sla.model';

@Component({
  selector: 'app-dashboard-sla',
  standalone: true,
  imports: [CommonModule],
  template: `
    <section class="page">
      <header class="page-header">
        <div>
          <h2>Dashboard de SLA & Alertas</h2>
          <p>Eventos processados via RabbitMQ</p>
        </div>
        <button class="btn-secondary" (click)="carregar()" [disabled]="carregando()">
          Atualizar
        </button>
      </header>

      <div class="kpi-grid">
        <div class="kpi-card ok">
          <span class="kpi-label">NO PRAZO</span>
          <strong class="kpi-value">{{ noPrazo() }}</strong>
        </div>
        <div class="kpi-card warn">
          <span class="kpi-label">EM RISCO</span>
          <strong class="kpi-value">{{ emRisco() }}</strong>
        </div>
        <div class="kpi-card danger">
          <span class="kpi-label">VIOLADO</span>
          <strong class="kpi-value">{{ violado() }}</strong>
        </div>
      </div>

      @if (erro()) {
        <div class="alert-error">{{ erro() }}</div>
      }

      @if (carregando()) {
        <p class="muted">Carregando alertas de SLA...</p>
      } @else {
        <div class="card table-wrap">
          <table>
            <thead>
              <tr>
                <th>Código</th>
                <th>Status Remessa</th>
                <th>SLA</th>
                <th>Mensagem</th>
                <th>Avaliado em</th>
              </tr>
            </thead>
            <tbody>
              @for (a of alertas(); track a.id) {
                <tr>
                  <td data-label="Código"><strong>{{ a.codigoRastreio }}</strong></td>
                  <td data-label="Status Remessa">{{ a.statusRemessa }}</td>
                  <td data-label="SLA">
                    <span class="badge" [class]="'badge ' + a.statusSla.toLowerCase()">
                      {{ a.statusSla }}
                    </span>
                  </td>
                  <td data-label="Mensagem" class="cell-message">{{ a.mensagem }}</td>
                  <td data-label="Avaliado em">{{ a.avaliadoEm | date: 'dd/MM/yyyy HH:mm:ss' }}</td>
                </tr>
              } @empty {
                <tr class="empty-row">
                  <td colspan="5" class="empty">Nenhum alerta de SLA registrado ainda.</td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      }
    </section>
  `,
  styles: [`
    * { box-sizing: border-box; }
    .page { padding: 1.5rem; font-family: system-ui, sans-serif; color: #1f2937; max-width: 100%; overflow-x: hidden; }
    .page-header { display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 0.75rem; margin-bottom: 1rem; }
    .page-header h2 { margin: 0; font-size: 1.5rem; }
    .page-header p { margin: 0.25rem 0 0; color: #6b7280; font-size: 0.9rem; }
    .btn-secondary { background: #f3f4f6; color: #1f2937; border: 1px solid #d1d5db; border-radius: 6px; padding: 0.5rem 1rem; cursor: pointer; }
    .kpi-grid { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 1rem; margin-bottom: 1rem; }
    .kpi-card { background: #fff; border: 1px solid #e5e7eb; border-left: 4px solid #6b7280; border-radius: 8px; padding: 1rem; display: flex; flex-direction: column; gap: 0.25rem; min-width: 0; }
    .kpi-card.ok { border-left-color: #16a34a; }
    .kpi-card.warn { border-left-color: #d97706; }
    .kpi-card.danger { border-left-color: #dc2626; }
    .kpi-label { font-size: 0.8rem; font-weight: 600; color: #6b7280; }
    .kpi-value { font-size: 1.75rem; }
    .card { background: #fff; border: 1px solid #e5e7eb; border-radius: 8px; overflow-x: auto; }
    table { width: 100%; border-collapse: collapse; }
    th, td { text-align: left; padding: 0.75rem 1rem; border-bottom: 1px solid #e5e7eb; font-size: 0.9rem; overflow-wrap: anywhere; }
    th { background: #f9fafb; font-weight: 600; color: #374151; }
    .badge { display: inline-block; padding: 0.2rem 0.6rem; border-radius: 999px; font-size: 0.78rem; font-weight: 600; white-space: nowrap; }
    .badge.no_prazo { background: #dcfce7; color: #166534; }
    .badge.em_risco { background: #fef3c7; color: #92400e; }
    .badge.violado { background: #fee2e2; color: #991b1b; }
    .alert-error { background: #fee2e2; color: #991b1b; padding: 0.75rem 1rem; border-radius: 6px; margin-bottom: 1rem; overflow-wrap: anywhere; }
    .muted, .empty { color: #6b7280; text-align: center; padding: 1.5rem; }

    @media (max-width: 768px) {
      .page { padding: 1rem 0.75rem; }
      .page-header h2 { font-size: 1.25rem; }
      .kpi-grid { grid-template-columns: 1fr; gap: 0.65rem; }
      .kpi-card { flex-direction: row; align-items: center; justify-content: space-between; padding: 0.85rem 1rem; }
      .kpi-value { font-size: 1.4rem; }
      .card.table-wrap { background: transparent; border: none; overflow: visible; }
      table, tbody, tr, td { display: block; width: 100%; }
      thead { display: none; }
      tbody tr {
        background: #fff;
        border: 1px solid #e5e7eb;
        border-radius: 8px;
        margin-bottom: 0.75rem;
        padding: 0.25rem 0.75rem;
      }
      tbody tr:last-child { margin-bottom: 0; }
      tbody td {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        gap: 0.75rem;
        padding: 0.55rem 0;
        border-bottom: 1px solid #f3f4f6;
        text-align: right;
      }
      tbody td:last-child { border-bottom: none; }
      tbody td::before {
        content: attr(data-label);
        font-weight: 600;
        color: #4b5563;
        font-size: 0.8rem;
        text-align: left;
        flex-shrink: 0;
      }
      tbody td.cell-message {
        flex-direction: column;
        align-items: flex-start;
        text-align: left;
        gap: 0.25rem;
      }
      tbody tr.empty-row td { display: block; text-align: center; }
      tbody tr.empty-row td::before { content: none; }
    }
  `],
})
export class DashboardSlaComponent implements OnInit {
  private readonly service = inject(AlertaSlaService);

  readonly alertas = signal<AlertaSla[]>([]);
  readonly carregando = signal(false);
  readonly erro = signal<string | null>(null);

  readonly noPrazo = computed(() => this.alertas().filter((a) => a.statusSla === 'NO_PRAZO').length);
  readonly emRisco = computed(() => this.alertas().filter((a) => a.statusSla === 'EM_RISCO').length);
  readonly violado = computed(() => this.alertas().filter((a) => a.statusSla === 'VIOLADO').length);

  ngOnInit(): void {
    this.carregar();
  }

  carregar(): void {
    this.carregando.set(true);
    this.erro.set(null);

    this.service.listar().subscribe({
      next: (dados) => {
        this.alertas.set(dados);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar os alertas de SLA via API Gateway (http://localhost:8080).');
        this.carregando.set(false);
      },
    });
  }
}