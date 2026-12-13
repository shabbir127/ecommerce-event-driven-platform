
package com.ecommerce.order.service.impl;

import com.ecommerce.order.dto.request.OrderRequest;
import com.ecommerce.order.dto.response.OrderResponse;
import com.ecommerce.order.entity.Order;
import com.ecommerce.order.exception.OrderNotFoundException;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.order.service.OrderService;
import com.ecommerce.order.event.OrderCreatedEvent;
import com.ecommerce.order.producer.OrderEventProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderEventProducer orderEventProducer;

    @Override
    public OrderResponse createOrder(OrderRequest request) {
        /*
     1. Create Order (Build Order entity)
     2. Save Order (PostgreSQL generates Order ID)
     3. Create Event (Build OrderCreatedEvent using saved data)
     4. Publish to Kafka (order-created topic)
      */

        //Order is randomly created with customerID
        Order order = Order.builder()
                .orderNumber("ORD-" + UUID.randomUUID())
                .customerId(request.getCustomerId())
                .totalAmount(request.getTotalAmount())
                .status("CREATED")
                .build();
        //save order in database
        Order savedOrder = orderRepository.save(order);
        //create kafka event
        OrderCreatedEvent event = OrderCreatedEvent.builder()
                .orderId(savedOrder.getId())
                .customerId(savedOrder.getCustomerId())
                .totalAmount(savedOrder.getTotalAmount())
                .createdAt(savedOrder.getCreatedAt())
                .build();
        //Publish event to kafka
        orderEventProducer.sendOrderCreatedEvent(event);

        return mapToResponse(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new OrderNotFoundException("Order not found with ID: " + id));

        return mapToResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {

        return orderRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public OrderResponse updateOrder(Long id, OrderRequest request) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new OrderNotFoundException("Order not found with ID: " + id));

        order.setCustomerId(request.getCustomerId());
        order.setTotalAmount(request.getTotalAmount());

        Order updatedOrder = orderRepository.save(order);

        return mapToResponse(updatedOrder);
    }

    @Override
    public void deleteOrder(Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new OrderNotFoundException("Order not found with ID: " + id));

        orderRepository.delete(order);
    }

    private OrderResponse mapToResponse(Order order) {

        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .customerId(order.getCustomerId())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .build();
    }

    @Override
    public OrderResponse updateOrderStatus(Long id, String status) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new OrderNotFoundException("Order not found with ID: " + id));

        List<String> validStatuses = List.of(
                "CREATED",
                "PAYMENT_PENDING",
                "CONFIRMED",
                "PAYMENT_FAILED",
                "SHIPPED",
                "DELIVERED",
                "CANCELLED"
        );

        String newStatus = status.toUpperCase();

        if (!validStatuses.contains(newStatus)) {
            throw new IllegalArgumentException("Invalid order status: " + status);
        }

        if (!isValidTransition(order.getStatus(), newStatus)) {
            throw new IllegalArgumentException(
                    "Cannot change order status from "
                            + order.getStatus() + " to " + newStatus);
        }

        order.setStatus(newStatus);

        return mapToResponse(orderRepository.save(order));
    }

    private boolean isValidTransition(String currentStatus, String newStatus) {

        return switch (currentStatus) {
            case "CREATED" ->
                    newStatus.equals("PAYMENT_PENDING")
                            || newStatus.equals("CANCELLED");

            case "PAYMENT_PENDING" ->
                    newStatus.equals("CONFIRMED")
                            || newStatus.equals("PAYMENT_FAILED")
                            || newStatus.equals("CANCELLED");

            case "PAYMENT_FAILED" ->
                    newStatus.equals("PAYMENT_PENDING")
                            || newStatus.equals("CANCELLED");

            case "CONFIRMED" ->
                    newStatus.equals("SHIPPED")
                            || newStatus.equals("CANCELLED");

            case "SHIPPED" ->
                    newStatus.equals("DELIVERED");

            case "DELIVERED", "CANCELLED" -> false;

            default -> false;
        };
    }


}
