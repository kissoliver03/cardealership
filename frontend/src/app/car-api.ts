import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../environments/environment';
import { AvailabilityResponse, BookingRequest, Car, Category, Rental, Reservation } from './models';

@Injectable({
  providedIn: 'root',
})
export class CarApi {
  private readonly http = inject(HttpClient);

  findCategories(): Observable<Category[]> {
    return this.http.get<Category[]>(`${environment.apiUrl}/categories`);
  }

  findAvailableCars(categoryId?: number | null): Observable<Car[]> {
    let params = new HttpParams();
    if (categoryId != null) {
      params = params.set('categoryId', categoryId);
    }
    return this.http.get<Car[]>(`${environment.apiUrl}/cars/available`, { params });
  }

  checkAvailability(carId: number, fromDate: string, toDate: string, customerId?: number | null): Observable<AvailabilityResponse> {
    let params = new HttpParams().set('fromDate', fromDate).set('toDate', toDate);
    if (customerId != null) {
      params = params.set('customerId', customerId);
    }
    return this.http.get<AvailabilityResponse>(`${environment.apiUrl}/cars/${carId}/availability`, { params });
  }

  createReservation(request: BookingRequest): Observable<Reservation> {
    return this.http.post<Reservation>(`${environment.apiUrl}/reservations`, request);
  }

  startRental(request: BookingRequest): Observable<Rental> {
    return this.http.post<Rental>(`${environment.apiUrl}/rentals`, request);
  }

  findReservations(customerId: number): Observable<Reservation[]> {
    const params = new HttpParams().set('customerId', customerId);
    return this.http.get<Reservation[]>(`${environment.apiUrl}/reservations`, { params });
  }

  cancelReservation(reservationId: number, customerId: number): Observable<void> {
    const params = new HttpParams().set('customerId', customerId);
    return this.http.delete<void>(`${environment.apiUrl}/reservations/${reservationId}`, { params });
  }

  findRentals(customerId: number): Observable<Rental[]> {
    const params = new HttpParams().set('customerId', customerId);
    return this.http.get<Rental[]>(`${environment.apiUrl}/rentals`, { params });
  }
}
