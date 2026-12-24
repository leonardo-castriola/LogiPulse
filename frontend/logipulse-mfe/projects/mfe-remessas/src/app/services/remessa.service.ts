import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CriarRemessaRequest, Remessa, StatusRemessa } from '../models/remessa.model';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class RemessaService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/remessas`;

  listar(): Observable<Remessa[]> {
    return this.http.get<Remessa[]>(this.baseUrl);
  }

  criar(payload: CriarRemessaRequest): Observable<Remessa> {
    return this.http.post<Remessa>(this.baseUrl, payload);
  }

  atualizarStatus(id: string, novoStatus: StatusRemessa): Observable<Remessa> {
    return this.http.patch<Remessa>(`${this.baseUrl}/${id}/status`, { novoStatus });
  }
}
