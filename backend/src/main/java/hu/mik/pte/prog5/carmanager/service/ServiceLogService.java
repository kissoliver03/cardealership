package hu.mik.pte.prog5.carmanager.service;

import hu.mik.pte.prog5.carmanager.model.Car;
import hu.mik.pte.prog5.carmanager.model.CarStatus;
import hu.mik.pte.prog5.carmanager.model.ServiceLog;
import hu.mik.pte.prog5.carmanager.repository.CarRepository;
import hu.mik.pte.prog5.carmanager.repository.ServiceLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ServiceLogService {

    private final ServiceLogRepository serviceLogRepository;
    private final CarRepository carRepository;

    public ServiceLogService(ServiceLogRepository serviceLogRepository, CarRepository carRepository) {
        this.serviceLogRepository = serviceLogRepository;
        this.carRepository = carRepository;
    }

    public List<ServiceLog> listAll() {
        return serviceLogRepository.findAllByOrderByFromDateDesc();
    }

    public List<ServiceLog> listByCar(Long carId) {
        return serviceLogRepository.findByCarCarIdOrderByFromDateDesc(carId);
    }

    @Transactional
    public ServiceLog sendToService(Car car, LocalDate fromDate, LocalDate toDate, String description, BigDecimal fee) {
        if (fromDate == null || toDate == null || fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("A szerviz kezdő dátuma nem lehet későbbi a záró dátumnál.");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("A szerviz leírása nem lehet üres.");
        }
        if (fee == null || fee.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("A szerviz díjának pozitívnak kell lennie.");
        }

        car.setStatus(CarStatus.MAINTENANCE);
        Car savedCar = carRepository.save(car);

        ServiceLog log = new ServiceLog(savedCar, fromDate, toDate, description.trim(), fee);
        return serviceLogRepository.save(log);
    }
}
