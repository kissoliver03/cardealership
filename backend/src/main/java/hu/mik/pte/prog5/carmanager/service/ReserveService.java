package hu.mik.pte.prog5.carmanager.service;

import hu.mik.pte.prog5.carmanager.model.Car;
import hu.mik.pte.prog5.carmanager.model.CarStatus;
import hu.mik.pte.prog5.carmanager.model.Customer;
import hu.mik.pte.prog5.carmanager.model.Reserve;
import hu.mik.pte.prog5.carmanager.repository.CarRepository;
import hu.mik.pte.prog5.carmanager.repository.CustomerRepository;
import hu.mik.pte.prog5.carmanager.repository.RentalRepository;
import hu.mik.pte.prog5.carmanager.repository.ReserveRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReserveService {

    private final ReserveRepository reserveRepository;
    private final RentalRepository rentalRepository;
    private final CarRepository carRepository;
    private final CustomerRepository customerRepository;

    public ReserveService(ReserveRepository reserveRepository,
                          RentalRepository rentalRepository,
                          CarRepository carRepository,
                          CustomerRepository customerRepository) {
        this.reserveRepository = reserveRepository;
        this.rentalRepository = rentalRepository;
        this.carRepository = carRepository;
        this.customerRepository = customerRepository;
    }

    public List<Reserve> listAll() {
        return reserveRepository.findAllByOrderByFromDateAsc();
    }

    public List<Reserve> listByCustomer(Long customerId) {
        return reserveRepository.findByCustomerCustomerIdOrderByFromDateAsc(customerId);
    }

    public boolean isCarAvailableForPeriod(Long carId, LocalDate fromDate, LocalDate toDate) {
        if (fromDate == null || toDate == null || fromDate.isAfter(toDate)) {
            return false;
        }
        Car car = carRepository.findById(carId).orElse(null);
        if (car == null || car.getStatus() == CarStatus.MAINTENANCE) {
            return false;
        }
        boolean rentalConflict = rentalRepository.hasConflictingRental(carId, fromDate, toDate);
        boolean reserveConflict = reserveRepository.hasConflictingReserve(carId, fromDate, toDate);
        return !rentalConflict && !reserveConflict;
    }

    @Transactional
    public Reserve createReservation(Long carId, Long customerId, LocalDate fromDate, LocalDate toDate) {
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new IllegalArgumentException("Nem található autó az adott azonosítóval."));
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Nem található ügyfél az adott azonosítóval."));

        if (fromDate == null || toDate == null || fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("A kezdő dátum nem lehet későbbi a záró dátumnál.");
        }

        if (!isCarAvailableForPeriod(carId, fromDate, toDate)) {
            throw new IllegalStateException("Az autó nem elérhető a kiválasztott időszakra.");
        }

        Reserve reserve = new Reserve(customer, car, fromDate, toDate);
        return reserveRepository.save(reserve);
    }

    @Transactional
    public void cancelReservationByAdmin(Long reserveId) {
        Reserve reserve = reserveRepository.findById(reserveId)
                .orElseThrow(() -> new IllegalArgumentException("A foglalás nem található."));
        Car car = reserve.getCar();
        reserveRepository.delete(reserve);
        reserveRepository.flush();

        boolean hasActiveRental = rentalRepository.findFirstByCarCarIdAndReturnDateIsNull(car.getCarId()).isPresent();
        boolean hasOtherReserve = reserveRepository.existsByCarCarId(car.getCarId());
        if (!hasActiveRental && !hasOtherReserve && car.getStatus() == CarStatus.RESERVED) {
            car.setStatus(CarStatus.AVAILABLE);
            carRepository.save(car);
        }
    }

    @Transactional
    public void cancelReservation(Long reserveId, Long customerId) {
        Reserve reserve = reserveRepository.findById(reserveId)
                .orElseThrow(() -> new IllegalArgumentException("A foglalás nem található."));

        if (!reserve.getCustomer().getCustomerId().equals(customerId)) {
            throw new IllegalStateException("Csak saját foglalás mondható vissza.");
        }

        Car car = reserve.getCar();
        reserveRepository.delete(reserve);
        reserveRepository.flush();

        boolean hasActiveRental = rentalRepository.findFirstByCarCarIdAndReturnDateIsNull(car.getCarId()).isPresent();
        boolean hasOtherReserve = reserveRepository.existsByCarCarId(car.getCarId());
        if (!hasActiveRental && !hasOtherReserve && car.getStatus() == CarStatus.RESERVED) {
            car.setStatus(CarStatus.AVAILABLE);
            carRepository.save(car);
        }
    }
}
