import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Chaveamento } from '../models/chaveamento.model';

@Injectable({
  providedIn: 'root',
})
export class ChaveamentoService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/chaveamento';

  obterChaveamento(): Observable<Chaveamento> {
    return this.http.get<Chaveamento>(this.apiUrl);
  }

  sortearChaveamento(): Observable<Chaveamento> {
    return this.http.post<Chaveamento>(`${this.apiUrl}/sortear`, {});
  }
}
