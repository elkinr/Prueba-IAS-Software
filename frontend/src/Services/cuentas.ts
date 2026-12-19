import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  MovimientosPageDto,
  TransferenciaRequestDto,
  TransferenciaResponseDto,
} from '../Models/cuenta';

import { environment } from '../Enviroment/enviroment';

@Injectable({ providedIn: 'root' })
export class CuentaApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = environment.apiBaseUrl;

  obtenerMovimientos(cuentaId: number, pagina = 0, tamano = 20): Observable<MovimientosPageDto> {
    const params = new HttpParams()
      .set('pagina', pagina)
      .set('tamano', tamano);

    return this.http.get<MovimientosPageDto>(`${this.baseUrl}/cuentas/${cuentaId}/movimientos`, {
      params,
    });
  }

  crearTransferencia(
    payload: TransferenciaRequestDto,
    idempotencyKey?: string
  ): Observable<TransferenciaResponseDto> {
    const headers = idempotencyKey
      ? new HttpHeaders({ 'Idempotency-Key': idempotencyKey })
      : undefined;

    return this.http.post<TransferenciaResponseDto>(`${this.baseUrl}/transferencia`, payload, {
      headers,
    });
  }
}