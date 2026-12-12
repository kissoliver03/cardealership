package hu.mik.pte.prog5.carmanager.controller;

import hu.mik.pte.prog5.carmanager.dto.BookingRequest;
import hu.mik.pte.prog5.carmanager.dto.ReservationDto;
import hu.mik.pte.prog5.carmanager.model.Reserve;
import hu.mik.pte.prog5.carmanager.service.RentalService;
import hu.mik.pte.prog5.carmanager.service.ReserveService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@Tag(name = "Reservations")
public class ReservationRestController {

    private final ReserveService reserveService;
    private final RentalService rentalService;

    public ReservationRestController(ReserveService reserveService, RentalService rentalService) {
        this.reserveService = reserveService;
        this.rentalService = rentalService;
    }

    @GetMapping
    public List<ReservationDto> findAll(@RequestParam(required = false) Long customerId) {
        List<Reserve> reserves = customerId != null
                ? reserveService.listByCustomer(customerId)
                : reserveService.listAll();
        return reserves.stream()
                .map(this::toDto)
                .toList();
    }

    @PostMapping
    public ResponseEntity<ReservationDto> create(@Valid @RequestBody BookingRequest request) {
        Reserve created = reserveService.createReservation(
                request.carId(), request.customerId(), request.fromDate(), request.toDate());
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(created));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@PathVariable Long id, @RequestParam(required = false) Long customerId) {
        if (customerId != null) {
            reserveService.cancelReservation(id, customerId);
        } else {
            reserveService.cancelReservationByAdmin(id);
        }
        return ResponseEntity.noContent().build();
    }

    private ReservationDto toDto(Reserve reserve) {
        BigDecimal fee = rentalService.calculateEstimatedFee(
                reserve.getCar().getCarId(),
                reserve.getCustomer().getCustomerId(),
                reserve.getFromDate(),
                reserve.getToDate()
        );
        return ReservationDto.from(reserve, fee);
    }
}
