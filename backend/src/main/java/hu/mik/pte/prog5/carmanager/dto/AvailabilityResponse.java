package hu.mik.pte.prog5.carmanager.dto;

import java.math.BigDecimal;

public record AvailabilityResponse(
        boolean available,
        long days,
        BigDecimal estimatedFee,
        boolean vipDiscountApplied
) {
}
