package hu.mik.pte.prog5.carmanager.repository;

import hu.mik.pte.prog5.carmanager.model.ServiceLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceLogRepository extends JpaRepository<ServiceLog, Long> {

    List<ServiceLog> findAllByOrderByFromDateDesc();

    List<ServiceLog> findByCarCarIdOrderByFromDateDesc(Long carId);
}
