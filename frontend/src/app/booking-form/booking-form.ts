import { Component, effect, inject, input, output, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { CarApi } from '../car-api';
import { I18nService } from '../i18n.service';
import { AvailabilityResponse, Car, LoginResponse } from '../models';

@Component({
  selector: 'app-booking-form',
  imports: [ReactiveFormsModule, DecimalPipe, RouterLink],
  templateUrl: './booking-form.html',
})
export class BookingForm {
  private readonly carApi = inject(CarApi);
  protected readonly i18n = inject(I18nService);

  readonly car = input.required<Car>();
  readonly user = input<LoginResponse | null>(null);
  readonly booked = output<string>();
  readonly cancel = output<void>();

  protected readonly today = this.formatIsoDate(new Date());
  protected readonly availability = signal<AvailabilityResponse | null>(null);
  protected readonly errorMessage = signal<string | null>(null);
  protected readonly submitting = signal(false);

  protected readonly form = new FormGroup({
    fromDate: new FormControl(this.today, { nonNullable: true, validators: [Validators.required] }),
    toDate: new FormControl(this.formatIsoDate(this.addDays(new Date(), 1)), {
      nonNullable: true,
      validators: [Validators.required],
    }),
  });

  constructor() {
    effect(() => {
      const selectedCar = this.car();
      if (selectedCar) {
        this.errorMessage.set(null);
        this.checkAvailability();
      }
    });
  }

  protected onFromDateChange(): void {
    let from = this.form.controls.fromDate.value;
    if (from && from < this.today) {
      from = this.today;
      this.form.controls.fromDate.setValue(from, { emitEvent: false });
    }
    const to = this.form.controls.toDate.value;
    if (from && to && to < from) {
      this.form.controls.toDate.setValue(from, { emitEvent: false });
    }
    this.checkAvailability();
  }

  protected onToDateChange(): void {
    let to = this.form.controls.toDate.value;
    if (to && to < this.today) {
      to = this.today;
      this.form.controls.toDate.setValue(to, { emitEvent: false });
    }
    const from = this.form.controls.fromDate.value;
    if (from && to && to < from) {
      this.form.controls.fromDate.setValue(to, { emitEvent: false });
    }
    this.checkAvailability();
  }

  protected isFutureBooking(): boolean {
    return this.form.controls.fromDate.value > this.today;
  }

  protected checkAvailability(): void {
    const from = this.form.controls.fromDate.value;
    const to = this.form.controls.toDate.value;
    if (!from || !to) {
      this.availability.set(null);
      return;
    }
    const customerId = this.user()?.customerId ?? null;
    this.carApi.checkAvailability(this.car().id, from, to, customerId).subscribe({
      next: (res) => {
        this.availability.set(res);
        this.errorMessage.set(null);
      },
      error: (err) => {
        this.availability.set(null);
        this.errorMessage.set(err?.error?.message ?? 'Error');
      },
    });
  }

  protected submit(): void {
    const currentUser = this.user();
    if (!currentUser || !currentUser.customerId) {
      return;
    }
    const avail = this.availability();
    if (!avail || !avail.available) {
      return;
    }
    const { fromDate, toDate } = this.form.getRawValue();
    const request = {
      carId: this.car().id,
      customerId: currentUser.customerId,
      fromDate,
      toDate,
    };

    this.submitting.set(true);
    this.errorMessage.set(null);

    if (this.isFutureBooking()) {
      this.carApi.createReservation(request).subscribe({
        next: () => {
          this.submitting.set(false);
          this.booked.emit(this.i18n.t('booking.success.future'));
        },
        error: (err) => {
          this.submitting.set(false);
          this.errorMessage.set(err?.error?.message ?? 'Error');
        },
      });
    } else {
      this.carApi.startRental(request).subscribe({
        next: () => {
          this.submitting.set(false);
          this.booked.emit(this.i18n.t('booking.success.immediate'));
        },
        error: (err) => {
          this.submitting.set(false);
          this.errorMessage.set(err?.error?.message ?? 'Error');
        },
      });
    }
  }

  private addDays(date: Date, days: number): Date {
    const result = new Date(date);
    result.setDate(result.getDate() + days);
    return result;
  }

  private formatIsoDate(date: Date): string {
    const y = date.getFullYear();
    const m = String(date.getMonth() + 1).padStart(2, '0');
    const d = String(date.getDate()).padStart(2, '0');
    return `${y}-${m}-${d}`;
  }
}
