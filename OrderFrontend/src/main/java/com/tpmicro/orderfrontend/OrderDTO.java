package com.tpmicro.orderfrontend;

import java.util.List;

/** Projection de la reponse GraphQL. Les champs correspondent a la requete envoyee. */
public record OrderDTO(String id, String orderDate, String status, double totalAmount, List<Item> items) {

	public record Item(String id, int quantity, double unitPrice, ProductDTO product) {
	}

	public record ProductDTO(String name, double price) {
	}
}
