package com.ecommerce.notification.service;

import com.ecommerce.notification.dto.response.NotificationResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface NotificationService {

    Page<NotificationResponse> getAllNotifications(Pageable pageable);

    Page<NotificationResponse> getNotificationsByCustomerId(Long customerId, Pageable pageable);

}