import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RemessaService } from '../services/remessa.service';
import { CriarRemessaRequest, Remessa, StatusRemessa } from '../models/remessa.model';

@Component({
  selector: 'app-remessas-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <section class="page">
      <header class="page-header">
        <div>
          <h2>Gestão de Remessas</h2>
          <p>{{ totalRemessas() }} remessa(s) cadastrada(s)</p>
        </div>
        <button class="btn-secondary" (click)="carregar()" [disabled]="carregando()">
          Atualizar
        </button>
      </header>

      <form class="card form-grid" (ngSubmit)="salvar()">
        <input
          type="text"
          [(ngModel)]="nova.codigoRastreio"
          name="codigoRastreio"
          placeholder="Código (ex: LP-RJ2026B)"
          required
        />
        <input
          type="text"
          [(ngModel)]="nova.origem"
          name="origem"
          placeholder="Origem (ex: Rio de Janeiro - RJ)"
          required
        />
        <input
          type="text"
          [(ngModel)]="nova.destino"
          name="destino"
          placeholder="Destino (ex: São Paulo - SP)"
          required
        />
        <input
          type="text"
          [(ngModel)]="nova.transportadora"
          name="transportadora"
          placeholder="Transportadora"
          required
        />
        <input
          type="datetime-local"
          [(ngModel)]="prazoLocal"
          name="prazoLimite"
          required
        />
        <button type="submit" class="btn-primary" [disabled]="carregando()">
          + Nova Remessa
        </button>
      </form>

      @if (erro()) {
        <div class="alert-error">{{ erro() }}</div>
      }

      @if (carregando()) {
        <p class="muted">Carregando remessas...</p>
      } @else {
        <div class="card table-wrap">
          <table>
            <thead>
              <tr>
                <th>Código</th>
                <th>Rota</th>
                <th>Transportadora</th>
                <th>Prazo Limite</th>
                <th>Status</th>
                <th>Avançar Status</th>
              </tr>
            </thead>
            <tbody>
              @for (r of remessas(); track r.id) {
                <tr>
                  <td data-label="Código"><strong>{{ r.codigoRastreio }}</strong></td>
                  <td data-label="Rota">{{ r.origem }} → {{ r.destino }}</td>
                  <td data-label="Transportadora">{{ r.transportadora }}</td>
                  <td data-label="Prazo Limite">{{ r.prazoLimite | date: 'dd/MM/yyyy HH:mm' }}</td>
                  <td data-label="Status">
                    <span class="badge">{{ r.status }}</span>
                  </td>
                  <td data-label="Avançar Status">
                    <select
                      [ngModel]="r.status"
                      (ngModelChange)="mudarStatus(r.id, $event)"
                    >
                      @for (s of statusOptions; track s) {
                        <option [value]="s">{{ s }}</option>
                      }
                    </select>
                  </td>
                </tr>
              } @empty {
                <tr class="empty-row">
                  <td colspan="6" class="empty">Nenhuma remessa encontrada.</td>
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
    .card { background: #fff; border: 1px solid #e5e7eb; border-radius: 8px; padding: 1rem; margin-bottom: 1rem; }
    .form-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(170px, 1fr)); gap: 0.75rem; }
    input, select { width: 100%; min-width: 0; padding: 0.5rem 0.75rem; border: 1px solid #d1d5db; border-radius: 6px; font-size: 0.9rem; background: #fff; }
    .btn-primary { background: #2563eb; color: #fff; border: none; border-radius: 6px; padding: 0.55rem 1rem; cursor: pointer; font-weight: 600; width: 100%; }
    .btn-secondary { background: #f3f4f6; color: #1f2937; border: 1px solid #d1d5db; border-radius: 6px; padding: 0.5rem 1rem; cursor: pointer; }
    .table-wrap { overflow-x: auto; padding: 0; }
    table { width: 100%; border-collapse: collapse; }
    th, td { text-align: left; padding: 0.75rem 1rem; border-bottom: 1px solid #e5e7eb; font-size: 0.9rem; overflow-wrap: anywhere; }
    th { background: #f9fafb; font-weight: 600; color: #374151; }
    .badge { display: inline-block; padding: 0.2rem 0.6rem; border-radius: 999px; background: #e0f2fe; color: #0369a1; font-size: 0.78rem; font-weight: 600; white-space: nowrap; }
    .alert-error { background: #fee2e2; color: #991b1b; padding: 0.75rem 1rem; border-radius: 6px; margin-bottom: 1rem; overflow-wrap: anywhere; }
    .muted, .empty { color: #6b7280; text-align: center; padding: 1.5rem; }

    @media (max-width: 768px) {
      .page { padding: 1rem 0.75rem; }
      .page-header h2 { font-size: 1.25rem; }
      .form-grid { grid-template-columns: 1fr; }
      .table-wrap { background: transparent; border: none; overflow: visible; }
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
        align-items: center;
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
      tbody td select { max-width: 170px; }
      tbody tr.empty-row td { display: block; text-align: center; }
      tbody tr.empty-row td::before { content: none; }
    }
  `],
})
export class RemessasListComponent implements OnInit {
  private readonly service = inject(RemessaService);

  readonly remessas = signal<Remessa[]>([]);
  readonly carregando = signal(false);
  readonly erro = signal<string | null>(null);
  readonly totalRemessas = computed(() => this.remessas().length);

  readonly statusOptions: StatusRemessa[] = [
    'CRIADA',
    'COLETADA',
    'EM_TRANSITO',
    'ATRASADA',
    'ENTREGUE',
  ];

  prazoLocal = '2026-12-28T18:00';
  nova: CriarRemessaRequest = {
    codigoRastreio: '',
    origem: '',
    destino: '',
    transportadora: '',
    prazoLimite: '',
  };

  ngOnInit(): void {
    this.carregar();
  }

  carregar(limparErro = true): void {
    this.carregando.set(true);
    if (limparErro) {
      this.erro.set(null);
    }

    this.service.listar().subscribe({
      next: (dados) => {
        this.remessas.set(dados);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar as remessas via API Gateway (http://localhost:8080).');
        this.carregando.set(false);
      },
    });
  }

  salvar(): void {
    const payload: CriarRemessaRequest = {
      ...this.nova,
      prazoLimite: new Date(this.prazoLocal).toISOString(),
    };

    this.service.criar(payload).subscribe({
      next: () => {
        this.nova = { codigoRastreio: '', origem: '', destino: '', transportadora: '', prazoLimite: '' };
        this.carregar();
      },
      error: () => {
        this.erro.set('Erro ao criar remessa. Verifique se o código segue o padrão LP-XXXXXX e se o prazo é futuro.');
      },
    });
  }

  mudarStatus(id: string, novoStatus: StatusRemessa): void {
    this.erro.set(null);
    this.service.atualizarStatus(id, novoStatus).subscribe({
      next: (atualizada) => {
        this.remessas.update((lista) =>
          lista.map((item) => (item.id === id ? atualizada : item))
        );
      },
      error: (err) => {
        this.erro.set(err?.error?.detail ?? 'Erro ao atualizar status da remessa.');
        this.carregar(false);
      },
    });
  }
}