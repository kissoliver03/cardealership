import { Component, inject, input, output } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { Car } from '../models';
import { I18nService } from '../i18n.service';

@Component({
  selector: 'app-car-list',
  imports: [DecimalPipe],
  templateUrl: './car-list.html',
})
export class CarList {
  protected readonly i18n = inject(I18nService);
  readonly cars = input.required<Car[]>();
  readonly selectedId = input<number | null>(null);
  readonly details = output<Car>();
  readonly book = output<Car>();
}
