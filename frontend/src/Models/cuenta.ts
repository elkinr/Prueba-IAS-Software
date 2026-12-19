export enum TipoMovimiento {
  DEBITO = 'DEBITO',
  CREDITO = 'CREDITO'
}

export interface MovimientoDto {
  id: string;
  fechaHora: string;
  tipo: TipoMovimiento;
  contraparteEnmascarada: string;
  descripcion?: string;
  monto: number;
}

export interface MovimientosPageDto {
  pagina: number;
  tamano: number;
  totalElementos: number;
  movimientos: MovimientoDto[];
}

export interface TransferenciaRequestDto {
  cuentaOrigenId: number;
  cuentaDestinoNumero: string;
  monto: number;
  descripcion?: string;
}

export interface TransferenciaResponseDto {
  id: string;
  estado: string;
  monto: number;
  gmf: number;
  totalDebitado: number;
  fechaHora: string;
}

export interface ApiErrorDto {
  codigo?: string;
  mensaje?: string;
  erroresCampo?: Record<string, string>;
}