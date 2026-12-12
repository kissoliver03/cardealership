package hu.mik.pte.prog5.carmanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CategoryRequest(
        @NotBlank String name,
        @NotNull @Positive BigDecimal dailyFee
) {
}
