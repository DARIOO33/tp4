package com.tpmicro.bffservice;

import java.util.List;

/** Type Order du schema, alimente par order-service. */
public record Order(Long id, Long customerId, String orderDate, String status,
		double totalAmount, List<OrderItem> items) {
}
