package com.spring.JavaT.notification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Dispatches emails for notifications created by database triggers (Task 6).
 * Triggers insert rows into {@code notifications}; this service sends the email
 * and marks {@code email_sent = true}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationEmailService {

    private final NotificationMessageRepository notificationRepository;
    private final EmailService emailService;

    /**
     * Sends emails for all pending notifications linked to a bill.
     * Call after bill insert or payment insert (post-flush) so trigger rows exist.
     */
    @Transactional
    public void dispatchPendingForBill(Long billId) {
        List<NotificationMessage> pending =
                notificationRepository.findByRelatedBillIdAndEmailSentFalse(billId);
        pending.forEach(this::sendAndMark);
    }

    /** Sends emails for any unsent notifications (e.g. on startup catch-up). */
    @Transactional
    public void dispatchAllPending() {
        notificationRepository.findByEmailSentFalseOrderByCreatedAtAsc()
                .forEach(this::sendAndMark);
    }

    private void sendAndMark(NotificationMessage notification) {
        var customer = notification.getCustomer();
        String email = customer.getEmail();
        if (email == null || email.isBlank()) {
            log.warn("Skipping notification {} — customer {} has no email", notification.getId(), customer.getId());
            return;
        }

        emailService.sendBillingNotificationEmail(
                email,
                customer.getFirstName(),
                notification.getMessage(),
                notification.getNotificationType());

        notification.setEmailSent(true);
        notificationRepository.save(notification);
        log.info("Billing notification email queued for {} (type={})",
                email, notification.getNotificationType());
    }
}
