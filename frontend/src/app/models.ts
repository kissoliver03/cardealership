export interface Category {
  id: number;
  name: string;
  dailyFee: number;
}

export interface Car {
  id: number;
  licensePlate: string;
  categoryId: number;
  categoryName: string;
  dailyFee: number;
  manufacturer: string;
  model: string;
  mileage: number;
  status: string;
}

export interface AvailabilityResponse {
  available: boolean;
  days: number;
  estimatedFee: number;
  vipDiscountApplied: boolean;
}

export interface BookingRequest {
  carId: number;
  customerId: number;
  fromDate: string;
  toDate: string;
}

export interface Reservation {
  id: number;
  carId: number;
  licensePlate: string;
  carName: string;
  customerId: number;
  customerName: string;
  fromDate: string;
  toDate: string;
  estimatedFee: number;
}

export interface Rental {
  id: number;
  carId: number;
  licensePlate: string;
  carName: string;
  customerId: number;
  customerName: string;
  fromDate: string;
  toDate: string;
  returnDate: string | null;
  rentalFee: number | null;
  active: boolean;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface LoginResponse {
  username: string;
  roles: string[];
  customerId: number | null;
  customerFullName: string | null;
  regularCustomer: boolean;
}
