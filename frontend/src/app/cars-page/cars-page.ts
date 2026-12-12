import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { AuthService } from '../auth.service';
import { BookingForm } from '../booking-form/booking-form';
import { CarApi } from '../car-api';
import { CarList } from '../car-list/car-list';
import { I18nService } from '../i18n.service';
import { Car, Category } from '../models';

@Component({
  selector: 'app-cars-page',
  imports: [DecimalPipe, CarList, BookingForm],
  templateUrl: './cars-page.html',
})
export class CarsPage implements OnInit {
  private readonly carApi = inject(CarApi);
  protected readonly auth = inject(AuthService);
  protected readonly i18n = inject(I18nService);

  protected readonly cars = signal<Car[]>([]);
  protected readonly categories = signal<Category[]>([]);
  protected readonly searchQuery = signal('');
  protected readonly selectedCategoryId = signal<number | null>(null);
  protected readonly detailsCar = signal<Car | null>(null);
  protected readonly bookingCar = signal<Car | null>(null);
  protected readonly notice = signal<string | null>(null);

  protected readonly filteredCars = computed(() => {
    const query = this.searchQuery().trim().toLowerCase();
    const catId = this.selectedCategoryId();
    return this.cars().filter((car) => {
      const matchesCat = catId == null || car.categoryId === catId;
      const matchesQuery =
        !query ||
        car.licensePlate.toLowerCase().includes(query) ||
        car.manufacturer.toLowerCase().includes(query) ||
        car.model.toLowerCase().includes(query);
      return matchesCat && matchesQuery;
    });
  });

  ngOnInit(): void {
    this.loadData();
  }

  protected onSearch(event: Event): void {
    const target = event.target as HTMLInputElement;
    this.searchQuery.set(target.value);
  }

  protected onCategoryChange(event: Event): void {
    const target = event.target as HTMLSelectElement;
    this.selectedCategoryId.set(target.value ? Number(target.value) : null);
  }

  protected resetFilters(): void {
    this.searchQuery.set('');
    this.selectedCategoryId.set(null);
  }

  protected showDetails(car: Car): void {
    this.bookingCar.set(null);
    this.detailsCar.set(car);
  }

  protected startBooking(car: Car): void {
    this.detailsCar.set(null);
    this.notice.set(null);
    this.bookingCar.set(car);
  }

  protected onBooked(message: string): void {
    this.bookingCar.set(null);
    this.notice.set(message);
    this.loadData();
  }

  private loadData(): void {
    this.carApi.findCategories().subscribe((cats) => this.categories.set(cats));
    this.carApi.findAvailableCars().subscribe((cars) => this.cars.set(cars));
  }
}
