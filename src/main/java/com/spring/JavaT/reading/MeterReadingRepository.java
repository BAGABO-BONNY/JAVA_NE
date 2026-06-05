package com.spring.JavaT.reading;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface MeterReadingRepository extends JpaRepository<MeterReading, Long>, JpaSpecificationExecutor<MeterReading> {
    Optional<MeterReading> findByMeterIdAndReadingMonthAndReadingYear(
            Long meterId, int readingMonth, int readingYear);
    boolean existsByMeterIdAndReadingMonthAndReadingYear(
            Long meterId, int readingMonth, int readingYear);
}
