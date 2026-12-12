package hu.mik.pte.prog5.carmanager.dto;

import hu.mik.pte.prog5.carmanager.model.CarStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record CarRequest(
        @NotBlank String licensePlate,
        @NotNull Long categoryId,
        @NotBlank String manufacturer,
        @NotBlank String model,
        @NotNull @PositiveOrZero Integer mileage,
        @NotNull CarStatus status
) {
}
