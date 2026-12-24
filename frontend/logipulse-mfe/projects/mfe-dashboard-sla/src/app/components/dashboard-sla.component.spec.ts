import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { DashboardSlaComponent } from './dashboard-sla.component';
import { AlertaSla } from '../models/alerta-sla.model';
import { environment } from '../../environments/environment';

describe('DashboardSlaComponent', () => {
  let httpMock: HttpTestingController;
  const apiUrl = `${environment.apiUrl}/alertas-sla`;

  const alertasMock: AlertaSla[] = [
    {
      id: '1',
      remessaId: 'r-1',
      codigoRastreio: 'LP-RJ2026A',
      statusRemessa: 'COLETADA',
      statusSla: 'NO_PRAZO',
      mensagem: 'Remessa LP-RJ2026A dentro do prazo.',
      prazoLimite: '2026-12-28T18:00:00Z',
      avaliadoEm: '2026-12-24T10:00:00Z',
    },
    {
      id: '2',
      remessaId: 'r-2',
      codigoRastreio: 'LP-RJ2026B',
      statusRemessa: 'EM_TRANSITO',
      statusSla: 'EM_RISCO',
      mensagem: 'Menos de 24h restantes.',
      prazoLimite: '2026-12-25T08:00:00Z',
      avaliadoEm: '2026-12-24T10:05:00Z',
    },
    {
      id: '3',
      remessaId: 'r-3',
      codigoRastreio: 'LP-RJ2026C',
      statusRemessa: 'ATRASADA',
      statusSla: 'VIOLADO',
      mensagem: 'SLA violado.',
      prazoLimite: '2026-12-23T18:00:00Z',
      avaliadoEm: '2026-12-24T10:10:00Z',
    },
    {
      id: '4',
      remessaId: 'r-4',
      codigoRastreio: 'LP-RJ2026D',
      statusRemessa: 'ATRASADA',
      statusSla: 'VIOLADO',
      mensagem: 'SLA violado novamente.',
      prazoLimite: '2026-12-23T12:00:00Z',
      avaliadoEm: '2026-12-24T10:15:00Z',
    },
  ];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DashboardSlaComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('deve calcular KPIs corretamente (NO_PRAZO, EM_RISCO, VIOLADO) e renderizar alertas', () => {
    const fixture = TestBed.createComponent(DashboardSlaComponent);
    fixture.detectChanges();

    const req = httpMock.expectOne(apiUrl);
    expect(req.request.method).toBe('GET');
    req.flush(alertasMock);

    fixture.detectChanges();
    const comp = fixture.componentInstance;
    const el = fixture.nativeElement as HTMLElement;

    expect(comp.noPrazo()).toBe(1);
    expect(comp.emRisco()).toBe(1);
    expect(comp.violado()).toBe(2);
    expect(el.textContent).toContain('LP-RJ2026A');
    expect(el.textContent).toContain('LP-RJ2026C');
  });

  it('deve exibir estado vazio quando não houver alertas', () => {
    const fixture = TestBed.createComponent(DashboardSlaComponent);
    fixture.detectChanges();
    httpMock.expectOne(apiUrl).flush([]);

    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'Nenhum alerta de SLA registrado ainda.'
    );
  });

  it('deve exibir erro amigável quando falhar ao carregar alertas de SLA', () => {
    const fixture = TestBed.createComponent(DashboardSlaComponent);
    fixture.detectChanges();
    httpMock.expectOne(apiUrl).error(new ProgressEvent('error'));

    fixture.detectChanges();
    expect(fixture.componentInstance.erro()).toContain('Não foi possível carregar os alertas de SLA');
  });
});
