package com.spring.JavaT.tariff;

import com.spring.JavaT.common.EntityStatus;
import com.spring.JavaT.common.TariffType;
import com.spring.JavaT.exception.BusinessException;
import com.spring.JavaT.exception.ResourceNotFoundException;
import com.spring.JavaT.tariff.dto.CreateTariffRequest;
import com.spring.JavaT.tariff.dto.TariffDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TariffService {

    private final TariffRepository tariffRepository;

    @Transactional
    public TariffDto create(CreateTariffRequest request) {
        validateRequest(request);
        validateVersioningRules(request);

        int nextVersion = tariffRepository.findTopByUtilityTypeOrderByVersionDesc(request.getUtilityType())
                .map(t -> t.getVersion() + 1)
                .orElse(1);

        // Close previous tariff — new version applies only to future billing cycles
        tariffRepository.findTopByUtilityTypeOrderByVersionDesc(request.getUtilityType())
                .ifPresent(previous -> {
                    if (previous.getEffectiveTo() == null) {
                        previous.setEffectiveTo(request.getEffectiveFrom().minusDays(1));
                        tariffRepository.save(previous);
                    }
                });

        Tariff tariff = Tariff.builder()
                .name(request.getName())
                .utilityType(request.getUtilityType())
                .tariffType(request.getTariffType())
                .version(nextVersion)
                .ratePerUnit(request.getRatePerUnit())
                .tier1Limit(request.getTier1Limit())
                .tier1Rate(request.getTier1Rate())
                .tier2Rate(request.getTier2Rate())
                .fixedCharge(request.getFixedCharge())
                .vatRate(request.getVatRate())
                .penaltyRate(request.getPenaltyRate())
                .effectiveFrom(request.getEffectiveFrom())
                .build();
        tariff.setStatus(EntityStatus.ACTIVE);
        return toDto(tariffRepository.save(tariff));
    }

    @Transactional(readOnly = true)
    public List<TariffDto> getAll() {
        return tariffRepository.findAll().stream().filter(t -> !t.isDeleted()).map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public TariffDto getById(Long id) {
        return toDto(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<TariffDto> getByUtilityType(com.spring.JavaT.common.UtilityType utilityType) {
        return tariffRepository.findByUtilityTypeOrderByVersionDesc(utilityType).stream()
                .filter(t -> !t.isDeleted())
                .map(this::toDto)
                .toList();
    }

    public Tariff findActiveForReading(com.spring.JavaT.meter.Meter meter, LocalDate readingDate) {
        var tariffs = tariffRepository.findActiveForDate(meter.getMeterType(), readingDate);
        if (tariffs.isEmpty()) {
            throw new BusinessException("No active tariff for " + meter.getMeterType() + " on " + readingDate,
                    HttpStatus.BAD_REQUEST, "NO_TARIFF");
        }
        return tariffs.getFirst();
    }

    public Tariff findOrThrow(Long id) {
        return tariffRepository.findById(id)
                .filter(t -> !t.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Tariff", "id", id));
    }

    private void validateRequest(CreateTariffRequest request) {
        if (request.getTariffType() == TariffType.FLAT && request.getRatePerUnit() == null) {
            throw new BusinessException("Flat tariff requires ratePerUnit", HttpStatus.BAD_REQUEST);
        }
        if (request.getTariffType() == TariffType.TIERED &&
                (request.getTier1Limit() == null || request.getTier1Rate() == null || request.getTier2Rate() == null)) {
            throw new BusinessException("Tiered tariff requires tier1Limit, tier1Rate, and tier2Rate",
                    HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Ensures new versions only apply to future billing cycles and do not overlap prior versions.
     */
    private void validateVersioningRules(CreateTariffRequest request) {
        tariffRepository.findTopByUtilityTypeOrderByVersionDesc(request.getUtilityType())
                .ifPresent(previous -> {
                    if (!request.getEffectiveFrom().isAfter(previous.getEffectiveFrom())) {
                        throw new BusinessException(
                                "effectiveFrom must be after previous tariff version (v"
                                        + previous.getVersion() + " from " + previous.getEffectiveFrom() + ")",
                                HttpStatus.BAD_REQUEST, "TARIFF_EFFECTIVE_DATE");
                    }
                });
    }

    private TariffDto toDto(Tariff t) {
        return TariffDto.builder()
                .id(t.getId())
                .name(t.getName())
                .utilityType(t.getUtilityType())
                .tariffType(t.getTariffType())
                .version(t.getVersion())
                .ratePerUnit(t.getRatePerUnit())
                .tier1Limit(t.getTier1Limit())
                .tier1Rate(t.getTier1Rate())
                .tier2Rate(t.getTier2Rate())
                .fixedCharge(t.getFixedCharge())
                .vatRate(t.getVatRate())
                .penaltyRate(t.getPenaltyRate())
                .effectiveFrom(t.getEffectiveFrom())
                .effectiveTo(t.getEffectiveTo())
                .status(t.getStatus())
                .createdAt(t.getCreatedAt())
                .build();
    }
}
