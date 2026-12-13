package com.ecommerce.order.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class ProductResponse {

    private Long id;
    private String name;
    private String sku;
    private String description;
    private BigDecimal price;
    private Integer availableQuantity;
    private LocalDateTime createdAt;
}
/*
 Example Request
{
  "name": "iPhone 17",
  "sku": "IPHONE-17-001",
  "description": "Apple smartphone",
  "price": 79999.00,
  "availableQuantity": 50
}

Example Response
{
  "id": 1,
  "name": "iPhone 17",
  "sku": "IPHONE-17-001",
  "description": "Apple smartphone",
  "price": 79999.00,
  "availableQuantity": 50,
  "createdAt": "2026-12-11T23:30:00"
}
 */