import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { ColombiaDatePipe } from '../../Pipes/colombia-date'; // ajusta ruta si difiere
import { CopCurrencyPipe } from '../../Pipes/cop_currence'; // ajusta ruta si difiere
import { MovimientoDto } from '../../Models/cuenta'; // ajusta ruta si difiere

@Component({
  selector: 'app-movimientos-lista',
  standalone: true,
  imports: [CommonModule, ColombiaDatePipe, CopCurrencyPipe],
  templateUrl: './lista-movimientos.html',
})
export class MovimientosListaComponent {
  @Input({ required: true }) movimientos: MovimientoDto[] = [];
  @Input({ required: true }) pagina = 0;
  @Input({ required: true }) tamano = 20;
  @Input({ required: true }) totalElementos = 0;
  @Input() cargando = false;

  @Output() cambiarPagina = new EventEmitter<number>();
  @Output() refrescar = new EventEmitter<void>();

  get totalPaginas(): number {
    const total = Number(this.totalElementos);
    const tamano = Number(this.tamano);

    if (!Number.isFinite(total) || total <= 0) {
      return 1;
    }
    if (!Number.isFinite(tamano) || !Number.isInteger(tamano) || tamano <= 0) {
      return 1;
    }

    return Math.max(1, Math.ceil(total / tamano));
  }

  enmascararContraparte(cuenta: string): string {
    if (!cuenta) return '';
    const ultimos4 = cuenta.slice(-4);
    return `••••${ultimos4}`;
  }
}