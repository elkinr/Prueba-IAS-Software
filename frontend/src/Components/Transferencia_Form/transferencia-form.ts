import { Component, EventEmitter, Input, Output, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { CuentaApiService } from '../../Services/cuentas';
import { ApiErrorDto, TransferenciaResponseDto } from '../../Models/cuenta';
import { CopCurrencyPipe } from '../../Pipes/cop_currence';

@Component({
  selector: 'app-transferencia-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, CopCurrencyPipe],
  templateUrl: './transferencia-form.html',
})
export class TransferenciaFormComponent {
  @Input({ required: true }) cuentaOrigenId!: number;
  @Output() transferenciaAprobada = new EventEmitter<TransferenciaResponseDto>();

  private readonly fb = inject(FormBuilder);
  private readonly api = inject(CuentaApiService);

  readonly form = this.fb.nonNullable.group({
    cuentaDestinoNumero: ['', [Validators.required, Validators.pattern(/^\d{10}$/)]],
    monto: [
      1000,
      [Validators.required, Validators.min(1000), Validators.max(20000000), Validators.pattern(/^\d+$/)],
    ],
    descripcion: ['', [Validators.maxLength(60)]],
  });

  readonly pendienteConfirmacion = signal(false);
  readonly enviando = signal(false);
  readonly errorGeneral = signal<string | null>(null);
  readonly erroresCampo = signal<Record<string, string>>({});
  readonly resultado = signal<TransferenciaResponseDto | null>(null);

  private claveIdempotenciaActual: string | null = null;

  solicitarConfirmacion(): void {
    this.errorGeneral.set(null);
    this.erroresCampo.set({});
    this.resultado.set(null);

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.claveIdempotenciaActual = crypto.randomUUID();
    this.pendienteConfirmacion.set(true);
  }

  cancelarConfirmacion(): void {
    this.pendienteConfirmacion.set(false);
  }

  confirmarYEnviar(): void {
    if (this.form.invalid || this.enviando()) return;

    const raw = this.form.getRawValue();
    this.enviando.set(true);
    this.errorGeneral.set(null);
    this.erroresCampo.set({});

    this.api
      .crearTransferencia(
        {
          cuentaOrigenId: this.cuentaOrigenId,
          cuentaDestinoNumero: raw.cuentaDestinoNumero,
          monto: Number(raw.monto),
          descripcion: raw.descripcion?.trim() || undefined,
        },
        this.claveIdempotenciaActual ?? undefined
      )
      .subscribe({
        next: (resp) => {
          this.enviando.set(false);
          this.pendienteConfirmacion.set(false);
          this.claveIdempotenciaActual = null;
          this.resultado.set(resp);
          this.form.reset({ cuentaDestinoNumero: '', monto: 1000, descripcion: '' });
          this.transferenciaAprobada.emit(resp);
        },
        error: (err: HttpErrorResponse) => {
          this.enviando.set(false);
          this.pendienteConfirmacion.set(false);
          this.mapearErrorApi(err);
        },
      });
  }

  private mapearErrorApi(err: HttpErrorResponse): void {
    const body = (err.error ?? {}) as ApiErrorDto;

    if (err.status === 400 && body.erroresCampo) {
      this.erroresCampo.set(body.erroresCampo);
      this.errorGeneral.set('Revisa los campos marcados.');
      return;
    }

    if (err.status === 403) {
      this.errorGeneral.set('La cuenta origen no pertenece al cliente autenticado.');
      return;
    }

    if (err.status === 404) {
      this.erroresCampo.set({ cuentaDestinoNumero: 'La cuenta destino no existe.' });
      return;
    }

    if (err.status === 422) {
      this.errorGeneral.set(body.mensaje ?? `Operación rechazada (${body.codigo ?? '422'}).`);
      return;
    }

    this.errorGeneral.set('No se pudo procesar la transferencia. Verifica el estado antes de reintentar.');
  }
}