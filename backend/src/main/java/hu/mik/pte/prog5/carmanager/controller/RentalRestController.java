package hu.mik.pte.prog5.carmanager.controller;

import hu.mik.pte.prog5.carmanager.dto.BookingRequest;
import hu.mik.pte.prog5.carmanager.dto.RentalDto;
import hu.mik.pte.prog5.carmanager.model.Rental;
import hu.mik.pte.prog5.carmanager.service.RentalService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/rentals")
@Tag(name = "Rentals")
public class RentalRestController {

    private final RentalService rentalService;

    public RentalRestController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @GetMapping
    public List<RentalDto> findAll(@RequestParam(required = false) Long customerId,
                                   @RequestParam(defaultValue = "false") boolean activeOnly) {
        List<Rental> rentals;
        if (customerId != null) {
            rentals = rentalService.getCustomerHistory(customerId);
        } else if (activeOnly) {
            rentals = rentalService.listActive();
        } else {
            rentals = rentalService.listAll();
        }
        return rentals.stream()
                .map(RentalDto::from)
                .toList();
    }

    @PostMapping
    public ResponseEntity<RentalDto> start(@Valid @RequestBody BookingRequest request) {
        Rental created = rentalService.startRental(
                request.carId(), request.customerId(), request.fromDate(), request.toDate());
        return ResponseEntity.status(HttpStatus.CREATED).body(RentalDto.from(created));
    }

    @PutMapping("/{carId}/return")
    public RentalDto returnCar(@PathVariable Long carId) {
        return RentalDto.from(rentalService.returnCar(carId, LocalDate.now()));
    }
}
