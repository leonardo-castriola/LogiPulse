import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AlertaSla } from '../models/alerta-sla.model';

@Injectable({ providedIn: 'root' })
export class AlertaSlaService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api/v1/alertas-sla';

  listar(): Observable<AlertaSla[]> {
    return this.http.get<AlertaSla[]>(this.baseUrl);
  }
}