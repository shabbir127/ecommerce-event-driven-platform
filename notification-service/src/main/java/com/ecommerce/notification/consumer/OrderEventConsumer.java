
package com.ecommerce.notification.consumer;

import com.ecommerce.notification.entity.Notification;
import com.ecommerce.notification.event.OrderCreatedEvent;
import com.ecommerce.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@Slf4j
@RequiredArgsConstructor
public class OrderEventConsumer {

    private final NotificationRepository notificationRepository;

    @KafkaListener(
            topics = "order-created",
            groupId = "notification-group"
    )
    public void consumeOrderCreatedEvent(OrderCreatedEvent event) {

        log.info("Received OrderCreatedEvent: {}", event);
        //check whether notification already exits
        if (notificationRepository.existsByOrderId(event.getOrderId())) {
            log.info("Notification already exists for Order ID: {}. Skipping duplicate.",
                    event.getOrderId());
            return;
        }
        Notification notification=Notification.builder()
                .orderId(event.getOrderId())
                .customerId(event.getCustomerId())
                .totalAmount(event.getTotalAmount())
                .message("Your order has been placed successfully.")
                .createdAt(LocalDateTime.now())
                .build();
        notificationRepository.save(notification);

        log.info(
                "New order notification: Order ID: {}, Customer ID: {}, Amount: {}",
                event.getOrderId(),
                event.getCustomerId(),
                event.getTotalAmount()
        );
    }
}
