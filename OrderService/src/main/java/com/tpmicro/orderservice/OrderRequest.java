package com.tpmicro.orderservice;

import java.util.List;

/** Corps attendu par POST /orders. Correspond a OrderInput du schema GraphQL. */
public record OrderRequest(Long customerId, List<Item> items) {

	public record Item(Long productId, int quantity) {
	}
}
