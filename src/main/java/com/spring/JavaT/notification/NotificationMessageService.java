package com.spring.JavaT.notification;

import com.spring.JavaT.customer.CustomerService;
import com.spring.JavaT.exception.ResourceNotFoundException;
import com.spring.JavaT.notification.dto.NotificationDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationMessageService {

    private final NotificationMessageRepository notificationRepository;
    private final CustomerService customerService;

    @Transactional(readOnly = true)
    public List<NotificationDto> getAll() {
        return notificationRepository.findAll().stream()
                .filter(n -> !n.isDeleted())
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> getMyNotifications(String userEmail) {
        var customer = customerService.findByUserEmailOrThrow(userEmail);
        return notificationRepository.findByCustomerIdOrderByCreatedAtDesc(customer.getId())
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public NotificationDto markAsRead(Long id, String userEmail) {
        var customer = customerService.findByUserEmailOrThrow(userEmail);
        NotificationMessage notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", id));
        if (!notification.getCustomer().getId().equals(customer.getId())) {
            throw new com.spring.JavaT.exception.ForbiddenException("Not your notification");
        }
        notification.setReadFlag(true);
        return toDto(notificationRepository.save(notification));
    }

    private NotificationDto toDto(NotificationMessage n) {
        return NotificationDto.builder()
                .id(n.getId())
                .customerId(n.getCustomer().getId())
                .message(n.getMessage())
                .notificationType(n.getNotificationType())
                .read(n.isReadFlag())
                .relatedBillId(n.getRelatedBill() != null ? n.getRelatedBill().getId() : null)
                .createdAt(n.getCreatedAt())
                .build();
    }
}
