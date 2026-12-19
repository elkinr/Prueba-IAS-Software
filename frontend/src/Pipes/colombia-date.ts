import { Pipe, PipeTransform } from '@angular/core';

@Pipe({ name: 'colombiaDate', standalone: true })
export class ColombiaDatePipe implements PipeTransform {
  private readonly formatter = new Intl.DateTimeFormat('es-CO', {
    timeZone: 'America/Bogota',
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  });

  transform(isoUtc: string | null | undefined): string {
    if (!isoUtc) return '';
    const date = new Date(isoUtc);
    if (Number.isNaN(date.getTime())) return isoUtc;
    return this.formatter.format(date);
  }
}