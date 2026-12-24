import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { App } from './app';
import { environment } from '../environments/environment';

describe('App', () => {
  let httpMock: HttpTestingController;
  const gw = environment.apiGatewayUrl;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should create the app and start in warming state', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('h1')?.textContent).toContain('LogiPulse');
    expect(compiled.querySelector('.status-pill')?.textContent).toContain('Acordando serviços...');

    httpMock.expectOne(`${gw}/actuator/health`).flush({ status: 'UP' });
    httpMock.expectOne(`${gw}/api/v1/remessas`).flush([]);
    httpMock.expectOne(`${gw}/api/v1/alertas-sla`).flush([]);
    fixture.destroy();
  });

  it('should transition status badge to Sistema Pronto when all services respond 200 OK', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();

    httpMock.expectOne(`${gw}/actuator/health`).flush({ status: 'UP' });
    httpMock.expectOne(`${gw}/api/v1/remessas`).flush([]);
    httpMock.expectOne(`${gw}/api/v1/alertas-sla`).flush([]);

    fixture.detectChanges();
    const pill = fixture.nativeElement.querySelector('.status-pill') as HTMLElement;
    expect(pill.classList.contains('ready')).toBe(true);
    expect(pill.textContent).toContain('Sistema Pronto');
    fixture.destroy();
  });
});
