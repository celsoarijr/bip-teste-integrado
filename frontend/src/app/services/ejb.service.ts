import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class EjbService {
  // Pointing to WildFly EJB exposed REST endpoint
  private apiUrl = '/ejb/ejb-api/transferir';

  constructor(private http: HttpClient) {}

  // Payload: { origemId: 1, destinoId: 2, valor: 100.00 }
  createTransferencia(payload: any): Observable<any> {
    return this.http.post<any>(this.apiUrl, payload);
  }
}
