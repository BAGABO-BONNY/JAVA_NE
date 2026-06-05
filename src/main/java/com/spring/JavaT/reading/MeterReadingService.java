package com.spring.JavaT.reading;

import com.spring.JavaT.common.EntityStatus;
import com.spring.JavaT.exception.BusinessException;
import com.spring.JavaT.exception.ResourceNotFoundException;
import com.spring.JavaT.meter.Meter;
import com.spring.JavaT.meter.MeterRepository;
import com.spring.JavaT.meter.MeterService;
import com.spring.JavaT.reading.dto.CaptureReadingRequest;
import com.spring.JavaT.reading.dto.MeterReadingDto;
import com.spring.JavaT.user.User;
import com.spring.JavaT.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MeterReadingService {

    private final MeterReadingRepository readingRepository;
    private final MeterService meterService;
    private final MeterRepository meterRepository;
    private final UserRepository userRepository;

    @Transactional
    public MeterReadingDto capture(CaptureReadingRequest request, String operatorEmail) {
        Meter meter = meterService.findOrThrow(request.getMeterId());

        if (!meter.isActive()) {
            throw new BusinessException("Meter must be active to capture readings",
                    HttpStatus.BAD_REQUEST, "METER_INACTIVE");
        }
        if (!meter.getCustomer().isActive()) {
            throw new BusinessException("Inactive customers cannot receive readings",
                    HttpStatus.BAD_REQUEST, "CUSTOMER_INACTIVE");
        }
        if (request.getCurrentReading().compareTo(request.getPreviousReading()) <= 0) {
            throw new BusinessException("Current reading must be greater than previous reading",
                    HttpStatus.BAD_REQUEST, "INVALID_READING");
        }

        if (request.getPreviousReading().compareTo(meter.getLastReadingValue()) != 0) {
            throw new BusinessException(
                    "Previous reading must match the meter's last recorded value ("
                            + meter.getLastReadingValue() + ")",
                    HttpStatus.BAD_REQUEST, "PREVIOUS_READING_MISMATCH");
        }

        int month = request.getReadingDate().getMonthValue();
        int year = request.getReadingDate().getYear();
        if (readingRepository.existsByMeterIdAndReadingMonthAndReadingYear(meter.getId(), month, year)) {
            throw new BusinessException("Only one reading per meter per month/year is allowed",
                    HttpStatus.CONFLICT, "DUPLICATE_READING");
        }

        User operator = userRepository.findByEmail(operatorEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", operatorEmail));

        MeterReading reading = MeterReading.builder()
                .meter(meter)
                .previousReading(request.getPreviousReading())
                .currentReading(request.getCurrentReading())
                .readingDate(request.getReadingDate())
                .readingMonth(month)
                .readingYear(year)
                .recordedBy(operator)
                .build();
        reading.setStatus(EntityStatus.ACTIVE);
        readingRepository.save(reading);

        meter.setLastReadingValue(request.getCurrentReading());
        meterRepository.save(meter);

        return toDto(reading);
    }

    @Transactional(readOnly = true)
    public List<MeterReadingDto> getAll() {
        return readingRepository.findAll().stream().filter(r -> !r.isDeleted()).map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public MeterReadingDto getById(Long id) {
        return toDto(findOrThrow(id));
    }

    public MeterReading findOrThrow(Long id) {
        return readingRepository.findById(id)
                .filter(r -> !r.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("MeterReading", "id", id));
    }

    private MeterReadingDto toDto(MeterReading r) {
        return MeterReadingDto.builder()
                .id(r.getId())
                .meterId(r.getMeter().getId())
                .meterNumber(r.getMeter().getMeterNumber())
                .previousReading(r.getPreviousReading())
                .currentReading(r.getCurrentReading())
                .consumption(r.getConsumption())
                .readingDate(r.getReadingDate())
                .readingMonth(r.getReadingMonth())
                .readingYear(r.getReadingYear())
                .recordedByEmail(r.getRecordedBy() != null ? r.getRecordedBy().getEmail() : null)
                .createdAt(r.getCreatedAt())
                .build();
    }
}
