package com.ecommerce.notification.service;

import com.ecommerce.notification.entity.Notification;

import java.util.List;

public interface NotificationService {

    List<Notification> getAllNotifications();

    List<Notification> getNotificationsByCustomerId(Long customerId);
}