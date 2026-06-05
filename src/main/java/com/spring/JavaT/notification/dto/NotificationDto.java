package com.spring.JavaT.notification.dto;

import com.spring.JavaT.notification.NotificationType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
@Schema(description = "Customer notification")
public class NotificationDto {
    private Long id;
    private Long customerId;
    private String message;
    private NotificationType notificationType;
    private boolean read;
    private Long relatedBillId;
    private Instant createdAt;
}
