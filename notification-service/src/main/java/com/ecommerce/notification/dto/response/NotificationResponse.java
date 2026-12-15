
package com.ecommerce.notification.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class NotificationResponse {

    private Long id;
    private Long orderId;
    private Long customerId;
    private BigDecimal totalAmount;
    private String message;
    private LocalDateTime createdAt;
}
