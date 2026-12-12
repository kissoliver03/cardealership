import { Component, inject, OnInit, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { AuthService } from '../auth.service';
import { CarApi } from '../car-api';
import { I18nService } from '../i18n.service';
import { Rental, Reservation } from '../models';

@Component({
  selector: 'app-reservations-page',
  imports: [DecimalPipe, RouterLink],
  templateUrl: './reservations-page.html',
})
export class ReservationsPage implements OnInit {
  private readonly carApi = inject(CarApi);
  protected readonly auth = inject(AuthService);
  protected readonly i18n = inject(I18nService);

  protected readonly reservations = signal<Reservation[]>([]);
  protected readonly rentals = signal<Rental[]>([]);

  ngOnInit(): void {
    this.load();
  }

  protected cancel(reservation: Reservation): void {
    const customerId = this.auth.currentUser()?.customerId;
    if (!customerId) {
      return;
    }
    if (!confirm(this.i18n.t('reservations.cancelConfirm'))) {
      return;
    }
    this.carApi.cancelReservation(reservation.id, customerId).subscribe({
      next: () => this.load(),
    });
  }

  private load(): void {
    const customerId = this.auth.currentUser()?.customerId;
    if (!customerId) {
      this.reservations.set([]);
      this.rentals.set([]);
      return;
    }
    this.carApi.findReservations(customerId).subscribe((res) => this.reservations.set(res));
    this.carApi.findRentals(customerId).subscribe((res) => this.rentals.set(res));
  }
}
