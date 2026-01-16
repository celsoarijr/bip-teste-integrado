import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {Transferencia} from '../model/transferencia.model';

@Injectable({ providedIn: 'root' })
export class TransferenciaService {
  private apiUrl = '/api/v1/transferencias';

  constructor(private http: HttpClient) {}

  // Example filter implementation
  findAll(origemId?: number, destinoId?: number): Observable<Transferencia[]> {
    let params = new HttpParams();
    if (origemId) params = params.set('origemId', origemId);
    if (destinoId) params = params.set('destinoId', destinoId);

    return this.http.get<Transferencia[]>(this.apiUrl, { params });
  }
}
