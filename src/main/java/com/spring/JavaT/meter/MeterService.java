package com.spring.JavaT.meter;

import com.spring.JavaT.common.EntityStatus;
import com.spring.JavaT.customer.CustomerService;
import com.spring.JavaT.exception.DuplicateResourceException;
import com.spring.JavaT.exception.ResourceNotFoundException;
import com.spring.JavaT.meter.dto.CreateMeterRequest;
import com.spring.JavaT.meter.dto.MeterDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Meter installation and lifecycle. Each meter belongs to exactly one customer;
 * one customer may have many meters (e.g. water + electricity).
 */
@Service
@RequiredArgsConstructor
public class MeterService {

    private final MeterRepository meterRepository;
    private final CustomerService customerService;

    @Transactional
    public MeterDto create(CreateMeterRequest request) {
        if (request.getCustomerId() == null) {
            throw new com.spring.JavaT.exception.BusinessException(
                    "Customer ID is required — every meter must be assigned to an existing customer",
                    org.springframework.http.HttpStatus.BAD_REQUEST, "CUSTOMER_REQUIRED");
        }
        if (meterRepository.existsByMeterNumber(request.getMeterNumber())) {
            throw new DuplicateResourceException("Meter", "meterNumber", request.getMeterNumber());
        }
        var customer = customerService.findOrThrow(request.getCustomerId());
        if (!customer.isActive()) {
            throw new com.spring.JavaT.exception.BusinessException(
                    "Inactive customers cannot receive new meters",
                    org.springframework.http.HttpStatus.BAD_REQUEST, "CUSTOMER_INACTIVE");
        }
        Meter meter = Meter.builder()
                .customer(customer)
                .meterNumber(request.getMeterNumber().strip())
                .meterType(request.getMeterType())
                .installationDate(request.getInstallationDate())
                .lastReadingValue(BigDecimal.ZERO)
                .build();
        meter.setStatus(EntityStatus.ACTIVE);
        return toDto(meterRepository.save(meter));
    }

    @Transactional(readOnly = true)
    public MeterDto getById(Long id) {
        return toDto(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<MeterDto> getByCustomerId(Long customerId) {
        return meterRepository.findByCustomerId(customerId).stream()
                .filter(m -> !m.isDeleted()).map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<MeterDto> getAll() {
        return meterRepository.findAll().stream().filter(m -> !m.isDeleted()).map(this::toDto).toList();
    }

    public Meter findOrThrow(Long id) {
        return meterRepository.findById(id)
                .filter(m -> !m.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Meter", "id", id));
    }

    @Transactional
    public MeterDto deactivate(Long id) {
        Meter meter = findOrThrow(id);
        meter.setStatus(EntityStatus.INACTIVE);
        return toDto(meterRepository.save(meter));
    }

    @Transactional
    public MeterDto activate(Long id) {
        Meter meter = findOrThrow(id);
        if (!meter.getCustomer().isActive()) {
            throw new com.spring.JavaT.exception.BusinessException(
                    "Cannot activate meter for an inactive customer",
                    org.springframework.http.HttpStatus.BAD_REQUEST, "CUSTOMER_INACTIVE");
        }
        meter.setStatus(EntityStatus.ACTIVE);
        return toDto(meterRepository.save(meter));
    }

    private MeterDto toDto(Meter m) {
        return MeterDto.builder()
                .id(m.getId())
                .customerId(m.getCustomer().getId())
                .customerName(m.getCustomer().getFullName())
                .meterNumber(m.getMeterNumber())
                .meterType(m.getMeterType())
                .installationDate(m.getInstallationDate())
                .lastReadingValue(m.getLastReadingValue())
                .status(m.getStatus())
                .createdAt(m.getCreatedAt())
                .build();
    }
}
