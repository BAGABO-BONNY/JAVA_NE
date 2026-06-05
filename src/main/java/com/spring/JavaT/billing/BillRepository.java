package com.spring.JavaT.billing;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface BillRepository extends JpaRepository<Bill, Long>, JpaSpecificationExecutor<Bill> {
    Optional<Bill> findByMeterIdAndBillingMonthAndBillingYear(
            Long meterId, int billingMonth, int billingYear);
    List<Bill> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
}
