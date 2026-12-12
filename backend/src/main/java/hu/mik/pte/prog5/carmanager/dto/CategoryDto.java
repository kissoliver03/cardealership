package hu.mik.pte.prog5.carmanager.dto;

import hu.mik.pte.prog5.carmanager.model.Category;

import java.math.BigDecimal;

public record CategoryDto(Long id, String name, BigDecimal dailyFee) {

    public static CategoryDto from(Category category) {
        return new CategoryDto(category.getCategoryId(), category.getCategoryName(), category.getDailyFee());
    }
}
