import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Equipe, NovaEquipe } from '../models/equipe.model';

@Injectable({
  providedIn: 'root',
})
export class EquipeService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = environment.apiUrl;

  listarEquipes(): Observable<Equipe[]> {
    return this.http.get<Equipe[]>(this.apiUrl);
  }

  criarEquipe(equipe: NovaEquipe): Observable<Equipe> {
    return this.http.post<Equipe>(this.apiUrl, equipe);
  }

  atualizarEquipe(id: number, equipe: NovaEquipe): Observable<Equipe> {
    return this.http.put<Equipe>(`${this.apiUrl}/${id}`, equipe);
  }

  excluirEquipe(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
