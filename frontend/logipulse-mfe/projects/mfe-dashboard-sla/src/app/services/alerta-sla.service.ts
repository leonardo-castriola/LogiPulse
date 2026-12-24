import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AlertaSla } from '../models/alerta-sla.model';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class AlertaSlaService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/alertas-sla`;

  listar(): Observable<AlertaSla[]> {
    return this.http.get<AlertaSla[]>(this.baseUrl);
  }
}
