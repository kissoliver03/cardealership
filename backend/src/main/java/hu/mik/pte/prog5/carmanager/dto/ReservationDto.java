package hu.mik.pte.prog5.carmanager.dto;

import hu.mik.pte.prog5.carmanager.model.Reserve;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReservationDto(
        Long id,
        Long carId,
        String licensePlate,
        String carName,
        Long customerId,
        String customerName,
        LocalDate fromDate,
        LocalDate toDate,
        BigDecimal estimatedFee
) {
    public static ReservationDto from(Reserve reserve, BigDecimal estimatedFee) {
        return new ReservationDto(
                reserve.getReserveId(),
                reserve.getCar().getCarId(),
                reserve.getCar().getLicensePlate(),
                reserve.getCar().getCarManufacturer() + " " + reserve.getCar().getCarModel(),
                reserve.getCustomer().getCustomerId(),
                reserve.getCustomer().getFullName(),
                reserve.getFromDate(),
                reserve.getToDate(),
                estimatedFee
        );
    }
}
