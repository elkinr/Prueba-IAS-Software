import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { interval, filter } from 'rxjs';
import { CuentaApiService } from '../../Services/cuentas';
import { MovimientoDto } from '../../Models/cuenta';
import { TransferenciaFormComponent } from '../../Components/Transferencia_Form/transferencia-form';
import { MovimientosListaComponent } from '../../Components/Lista_Movimientos/lista-movimientos';

@Component({
  selector: 'app-cuenta-detalle',
  standalone: true,
  imports: [TransferenciaFormComponent, MovimientosListaComponent],
  templateUrl: './cuenta-detalle.html',
})
export class CuentaDetallePage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly api = inject(CuentaApiService);
  private readonly destroyRef = inject(DestroyRef);

  readonly cuentaId = signal(1);
  readonly movimientos = signal<MovimientoDto[]>([]);
  readonly pagina = signal(0);
  readonly tamano = signal(20);
  readonly totalElementos = signal(0);
  readonly cargando = signal(false);
  readonly avisoEstado = signal('');

  ngOnInit(): void {
    const idParam = Number(this.route.snapshot.paramMap.get('cuentaId') ?? '1');
    this.cuentaId.set(Number.isFinite(idParam) && idParam > 0 ? idParam : 1);
    this.cargarMovimientos(0);

    interval(30000)
      .pipe(
        filter(() => typeof document === 'undefined' || document.visibilityState === 'visible'),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(() => this.cargarMovimientos(this.pagina()));
  }

  cargarMovimientos(paginaSolicitada = this.pagina()): void {
  const paginaSegura = Math.max(0, Number(paginaSolicitada) || 0);
  const tamanoActual = Number(this.tamano()) || 20;

  this.pagina.set(paginaSegura);
  this.cargando.set(true);

  this.api.obtenerMovimientos(this.cuentaId(), paginaSegura, tamanoActual).subscribe({
    next: (res: unknown) => {
      const esArray = Array.isArray(res);
      const objeto = !esArray && res && typeof res === 'object'
        ? (res as { content?: MovimientoDto[]; items?: MovimientoDto[]; totalElements?: number; total?: number })
        : null;

      const lista = esArray
        ? (res as MovimientoDto[])
        : (objeto?.content ?? objeto?.items ?? []);

      const total = esArray
        ? lista.length
        : Number(objeto?.totalElements ?? objeto?.total ?? lista.length);

      this.movimientos.set([...lista]);
      this.totalElementos.set(Number.isFinite(total) && total >= 0 ? total : lista.length);
      this.cargando.set(false);
    },
    error: () => {
      this.movimientos.set([]);
      this.totalElementos.set(0);
      this.cargando.set(false);
    },
  });
}

  onTransferenciaAprobada(): void {
    this.avisoEstado.set('Transferencia aprobada; actualizando movimientos.');
    this.cargarMovimientos(0);
  }
}