import {Injectable} from '@angular/core';
import {HttpClient, HttpParams} from '@angular/common/http'; // Import HttpParams
import {Observable} from 'rxjs';
import {Beneficio} from '../model/beneficio.mode';

@Injectable({
  providedIn: 'root'
})
export class BeneficioService {
  private apiUrl = '/api/v1/beneficios';

  constructor(private http: HttpClient) {
  }

  // Updated to accept optional filters
  findAll(filters?: {
    nome?: string;
    descricao?: string;
    valor?: number;
    ativo?: boolean | null
  }): Observable<Beneficio[]> {
    let params = new HttpParams();

    if (filters) {
      if (filters.nome) params = params.set('nome', filters.nome);
      if (filters.descricao) params = params.set('descricao', filters.descricao);
      if (filters.valor) params = params.set('valor', filters.valor);
      // Check for null/undefined specifically for boolean
      if (filters.ativo !== null && filters.ativo !== undefined) {
        params = params.set('ativo', filters.ativo);
      }
    }

    return this.http.get<Beneficio[]>(this.apiUrl, {params});
  }

  create(beneficio: Beneficio): Observable<Beneficio> {
    return this.http.post<Beneficio>(this.apiUrl, beneficio);
  }

  update(id: number, beneficio: Beneficio): Observable<Beneficio> {
    return this.http.put<Beneficio>(`${this.apiUrl}/${id}`, beneficio);
  }
}
