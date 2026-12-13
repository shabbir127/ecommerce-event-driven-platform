package com.ecommerce.order.producer;

import com.ecommerce.order.event.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventProducer {

    private static final String TOPIC= "order-created";

    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;

    public void sendOrderCreatedEvent(OrderCreatedEvent event)
    {
        log.info("Publishing OrderCreatedEvent for OrderId: {}", event.getOrderId());
        //kafka topic,key(event.getOrderId().toString()),value(event)
        kafkaTemplate.send(TOPIC, event.getOrderId().toString(), event);
        log.info("OrderCreatedEvent sent successfully for orderId: {}", event.getOrderId());
    }

}
