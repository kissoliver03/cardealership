package hu.mik.pte.prog5.carmanager.repository;

import hu.mik.pte.prog5.carmanager.model.Reserve;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReserveRepository extends JpaRepository<Reserve, Long> {

    List<Reserve> findAllByOrderByFromDateAsc();

    List<Reserve> findByCustomerCustomerIdOrderByFromDateAsc(Long customerId);

    boolean existsByCarCarId(Long carId);

    @Query("""
        SELECT COUNT(r) > 0
        FROM Reserve r
        WHERE r.car.carId = :carId
          AND :fromDate <= r.toDate
          AND :toDate >= r.fromDate
    """)
    boolean hasConflictingReserve(@Param("carId") Long carId,
                                  @Param("fromDate") LocalDate fromDate,
                                  @Param("toDate") LocalDate toDate);
}
