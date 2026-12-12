package hu.mik.pte.prog5.carmanager.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record BookingRequest(
        @NotNull Long carId,
        @NotNull Long customerId,
        @NotNull LocalDate fromDate,
        @NotNull LocalDate toDate
) {
}
