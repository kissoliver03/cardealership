package hu.mik.pte.prog5.carmanager.dto;

import hu.mik.pte.prog5.carmanager.model.Car;
import hu.mik.pte.prog5.carmanager.model.CarStatus;

import java.math.BigDecimal;

public record CarDto(
        Long id,
        String licensePlate,
        Long categoryId,
        String categoryName,
        BigDecimal dailyFee,
        String manufacturer,
        String model,
        Integer mileage,
        CarStatus status
) {
    public static CarDto from(Car car) {
        return new CarDto(
                car.getCarId(),
                car.getLicensePlate(),
                car.getCategory() != null ? car.getCategory().getCategoryId() : null,
                car.getCategoryName(),
                car.getDailyFee(),
                car.getCarManufacturer(),
                car.getCarModel(),
                car.getMileage(),
                car.getStatus()
        );
    }
}
