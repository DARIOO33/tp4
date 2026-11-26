package com.tpmicro.bffservice;

import java.util.List;

/** input OrderInput de la mutation createOrder. */
public record OrderInput(Long customerId, List<OrderItemInput> items) {

	public record OrderItemInput(Long productId, int quantity) {
	}
}
