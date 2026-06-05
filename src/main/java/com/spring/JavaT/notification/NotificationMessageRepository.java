package com.spring.JavaT.notification;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationMessageRepository extends JpaRepository<NotificationMessage, Long> {
    List<NotificationMessage> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<NotificationMessage> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<NotificationMessage> findByEmailSentFalseOrderByCreatedAtAsc();
    List<NotificationMessage> findByRelatedBillIdAndEmailSentFalse(Long billId);
}
