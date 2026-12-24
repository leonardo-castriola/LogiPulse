import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { RemessasListComponent } from './remessas-list.component';
import { Remessa } from '../models/remessa.model';
import { environment } from '../../environments/environment';

describe('RemessasListComponent', () => {
  let httpMock: HttpTestingController;
  const apiUrl = `${environment.apiUrl}/remessas`;

  const remessaMock: Remessa = {
    id: '69acff57-f827-4c64-90c9-66fd62854d67',
    codigoRastreio: 'LP-RJ2026A',
    origem: 'Rio de Janeiro - RJ',
    destino: 'São Paulo - SP',
    transportadora: 'LogiExpress',
    status: 'COLETADA',
    prazoLimite: '2026-12-28T18:00:00Z',
    atrasada: false,
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RemessasListComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('deve carregar e exibir a lista de remessas na inicialização', () => {
    const fixture = TestBed.createComponent(RemessasListComponent);
    fixture.detectChanges();

    const req = httpMock.expectOne(apiUrl);
    expect(req.request.method).toBe('GET');
    req.flush([remessaMock]);

    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;

    expect(fixture.componentInstance.totalRemessas()).toBe(1);
    expect(el.textContent).toContain('LP-RJ2026A');
    expect(el.textContent).toContain('COLETADA');
  });

  it('deve atualizar o status imediatamente no signal após PATCH 200 OK', () => {
    const fixture = TestBed.createComponent(RemessasListComponent);
    fixture.detectChanges();
    httpMock.expectOne(apiUrl).flush([remessaMock]);

    fixture.componentInstance.mudarStatus(remessaMock.id, 'EM_TRANSITO');

    const patchReq = httpMock.expectOne(`${apiUrl}/${remessaMock.id}/status`);
    expect(patchReq.request.method).toBe('PATCH');
    expect(patchReq.request.body).toEqual({ novoStatus: 'EM_TRANSITO' });
    patchReq.flush({ ...remessaMock, status: 'EM_TRANSITO' });

    fixture.detectChanges();
    expect(fixture.componentInstance.remessas()[0].status).toBe('EM_TRANSITO');
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('EM_TRANSITO');
  });

  it('deve exibir detalhe de erro ProblemDetail quando transição de status retornar 422', () => {
    const fixture = TestBed.createComponent(RemessasListComponent);
    fixture.detectChanges();
    httpMock.expectOne(apiUrl).flush([remessaMock]);

    fixture.componentInstance.mudarStatus(remessaMock.id, 'ENTREGUE');

    const patchReq = httpMock.expectOne(`${apiUrl}/${remessaMock.id}/status`);
    patchReq.flush(
      { detail: 'Transição inválida de COLETADA para ENTREGUE.' },
      { status: 422, statusText: 'Unprocessable Content' }
    );

    // Após erro, componente recarrega lista para manter select sincronizado
    httpMock.expectOne(apiUrl).flush([remessaMock]);
    fixture.detectChanges();

    expect(fixture.componentInstance.erro()).toBe(
      'Transição inválida de COLETADA para ENTREGUE.'
    );
  });

  it('deve exibir mensagem de erro quando falhar ao carregar remessas', () => {
    const fixture = TestBed.createComponent(RemessasListComponent);
    fixture.detectChanges();

    const req = httpMock.expectOne(apiUrl);
    req.error(new ProgressEvent('error'));

    fixture.detectChanges();
    expect(fixture.componentInstance.erro()).toContain('Não foi possível carregar as remessas');
  });
});
