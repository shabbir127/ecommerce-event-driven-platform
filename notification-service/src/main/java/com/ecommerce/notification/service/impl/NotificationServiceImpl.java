
package com.ecommerce.notification.service.impl;

import com.ecommerce.notification.dto.response.NotificationResponse;
import com.ecommerce.notification.entity.Notification;
import com.ecommerce.notification.repository.NotificationRepository;
import com.ecommerce.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    @Override
    public Page<NotificationResponse> getAllNotifications(Pageable pageable) {
        return notificationRepository.findAll(pageable)
                .map(this::mapToResponse);

    }

    @Override
    public Page<NotificationResponse> getNotificationsByCustomerId(Long customerId, Pageable pageable) {
        return notificationRepository.findByCustomerId(customerId, pageable)
                .map(this::mapToResponse);

    }

    private NotificationResponse mapToResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .orderId(notification.getOrderId())
                .customerId(notification.getCustomerId())
                .totalAmount(notification.getTotalAmount())
                .message(notification.getMessage())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}
