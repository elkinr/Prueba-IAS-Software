import { HttpInterceptorFn } from '@angular/common/http';
import { ClienteID } from '../Enum/cliente-id';

export const CLIENTE_ID_ACTIVO = ClienteID.ACTIVO;

export const cuentaHeadersInterceptor: HttpInterceptorFn = (req, next) => {
  const headers: Record<string, string> = {
    'X-Cliente-Id': req.headers.get('X-Cliente-Id') ?? CLIENTE_ID_ACTIVO,
  };

  if (req.method === 'POST' && req.url.includes('/transferencias') && !req.headers.has('Idempotency-Key')) {
    headers['Idempotency-Key'] = crypto.randomUUID();
  }

  return next(req.clone({ setHeaders: headers }));
};