package hu.mik.pte.prog5.carmanager.controller;

import hu.mik.pte.prog5.carmanager.dto.AvailabilityResponse;
import hu.mik.pte.prog5.carmanager.dto.CarDto;
import hu.mik.pte.prog5.carmanager.dto.CarRequest;
import hu.mik.pte.prog5.carmanager.model.Car;
import hu.mik.pte.prog5.carmanager.model.CarStatus;
import hu.mik.pte.prog5.carmanager.model.Category;
import hu.mik.pte.prog5.carmanager.model.Customer;
import hu.mik.pte.prog5.carmanager.service.CarService;
import hu.mik.pte.prog5.carmanager.service.CategoryService;
import hu.mik.pte.prog5.carmanager.service.CustomerService;
import hu.mik.pte.prog5.carmanager.service.RentalService;
import hu.mik.pte.prog5.carmanager.service.ReserveService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/cars")
@Tag(name = "Cars")
public class CarRestController {

    private final CarService carService;
    private final CategoryService categoryService;
    private final CustomerService customerService;
    private final ReserveService reserveService;
    private final RentalService rentalService;

    public CarRestController(CarService carService,
                             CategoryService categoryService,
                             CustomerService customerService,
                             ReserveService reserveService,
                             RentalService rentalService) {
        this.carService = carService;
        this.categoryService = categoryService;
        this.customerService = customerService;
        this.reserveService = reserveService;
        this.rentalService = rentalService;
    }

    @GetMapping
    public List<CarDto> findAll(@RequestParam(required = false) CarStatus status,
                                @RequestParam(required = false) Long categoryId) {
        return carService.listByStatus(status).stream()
                .filter(c -> categoryId == null || (c.getCategory() != null && categoryId.equals(c.getCategory().getCategoryId())))
                .map(CarDto::from)
                .toList();
    }

    @GetMapping("/available")
    public List<CarDto> findAvailable(@RequestParam(required = false) Long categoryId) {
        return carService.listAvailable().stream()
                .filter(c -> categoryId == null || (c.getCategory() != null && categoryId.equals(c.getCategory().getCategoryId())))
                .map(CarDto::from)
                .toList();
    }

    @GetMapping("/{id}")
    public CarDto findById(@PathVariable Long id) {
        Car car = carService.findById(id);
        if (car == null) {
            throw new NoSuchElementException("Car not found: " + id);
        }
        return CarDto.from(car);
    }

    @GetMapping("/{id}/availability")
    public AvailabilityResponse checkAvailability(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) Long customerId) {
        Car car = carService.findById(id);
        if (car == null) {
            throw new NoSuchElementException("Car not found: " + id);
        }
        if (fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date.");
        }

        boolean available = reserveService.isCarAvailableForPeriod(id, fromDate, toDate);
        long days = Math.max(1, ChronoUnit.DAYS.between(fromDate, toDate));
        boolean vip = false;
        BigDecimal estimatedFee;

        if (customerId != null) {
            Customer customer = customerService.findById(customerId)
                    .orElseThrow(() -> new NoSuchElementException("Customer not found: " + customerId));
            vip = Boolean.TRUE.equals(customer.getIsRegularCustomer());
            estimatedFee = rentalService.calculateEstimatedFee(id, customerId, fromDate, toDate);
        } else {
            estimatedFee = car.getDailyFee().multiply(BigDecimal.valueOf(days));
        }

        return new AvailabilityResponse(available, days, estimatedFee, vip);
    }

    @PostMapping
    public ResponseEntity<CarDto> create(@Valid @RequestBody CarRequest request) {
        Category category = categoryService.findById(request.categoryId());
        if (category == null) {
            throw new NoSuchElementException("Category not found: " + request.categoryId());
        }
        Car car = new Car(request.licensePlate(), category, request.manufacturer(), request.model(), request.mileage(), request.status());
        return ResponseEntity.status(HttpStatus.CREATED).body(CarDto.from(carService.save(car)));
    }

    @PutMapping("/{id}")
    public CarDto update(@PathVariable Long id, @Valid @RequestBody CarRequest request) {
        Car existing = carService.findById(id);
        if (existing == null) {
            throw new NoSuchElementException("Car not found: " + id);
        }
        Category category = categoryService.findById(request.categoryId());
        if (category == null) {
            throw new NoSuchElementException("Category not found: " + request.categoryId());
        }
        existing.setLicensePlate(request.licensePlate());
        existing.setCategory(category);
        existing.setCarManufacturer(request.manufacturer());
        existing.setCarModel(request.model());
        existing.setMileage(request.mileage());
        existing.setStatus(request.status());
        return CarDto.from(carService.save(existing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        Car existing = carService.findById(id);
        if (existing == null) {
            throw new NoSuchElementException("Car not found: " + id);
        }
        carService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
