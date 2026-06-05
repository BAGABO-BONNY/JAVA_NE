package com.spring.JavaT.tariff;

import com.spring.JavaT.common.UtilityType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TariffRepository extends JpaRepository<Tariff, Long>, JpaSpecificationExecutor<Tariff> {

    Optional<Tariff> findTopByUtilityTypeOrderByVersionDesc(UtilityType utilityType);

    @Query("""
            SELECT t FROM Tariff t
            WHERE t.utilityType = :utilityType
              AND t.deleted = false
              AND t.effectiveFrom <= :readingDate
              AND (t.effectiveTo IS NULL OR t.effectiveTo >= :readingDate)
            ORDER BY t.version DESC
            """)
    List<Tariff> findActiveForDate(@Param("utilityType") UtilityType utilityType,
                                   @Param("readingDate") LocalDate readingDate);

    List<Tariff> findByUtilityTypeOrderByVersionDesc(UtilityType utilityType);
}
