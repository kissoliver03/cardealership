package hu.mik.pte.prog5.carmanager.dto;

import hu.mik.pte.prog5.carmanager.model.Rental;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RentalDto(
        Long id,
        Long carId,
        String licensePlate,
        String carName,
        Long customerId,
        String customerName,
        LocalDate fromDate,
        LocalDate toDate,
        LocalDate returnDate,
        BigDecimal rentalFee,
        boolean active
) {
    public static RentalDto from(Rental rental) {
        return new RentalDto(
                rental.getRentalId(),
                rental.getCar().getCarId(),
                rental.getCar().getLicensePlate(),
                rental.getCar().getCarManufacturer() + " " + rental.getCar().getCarModel(),
                rental.getCustomer().getCustomerId(),
                rental.getCustomer().getFullName(),
                rental.getFromDate(),
                rental.getToDate(),
                rental.getReturnDate(),
                rental.getRentalFee(),
                rental.getReturnDate() == null
        );
    }
}
