package com.tpmicro.orderservice;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Commande client. "order" est un mot reserve SQL d'ou @Table(name = "orders").
 * Les champs correspondent au type Order du schema GraphQL du TP4.
 */
@Entity
@Table(name = "orders")
public class Order {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long customerId;

	private LocalDate orderDate;

	/** PENDING | VALIDATED | SHIPPED | CANCELLED */
	private String status;

	private double totalAmount;

	@OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<OrderItem> items = new ArrayList<>();

	public Order() {
	}

	public Order(Long customerId) {
		this.customerId = customerId;
		this.orderDate = LocalDate.now();
		this.status = "PENDING";
	}

	/** Ajoute une ligne et maintient les deux cotes de l'association. */
	public void addItem(OrderItem item) {
		item.setOrder(this);
		this.items.add(item);
	}

	/** Le montant total est toujours derive des lignes : jamais saisi par le client. */
	public void recomputeTotal() {
		this.totalAmount = items.stream()
				.mapToDouble(i -> i.getUnitPrice() * i.getQuantity())
				.sum();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getCustomerId() {
		return customerId;
	}

	public void setCustomerId(Long customerId) {
		this.customerId = customerId;
	}

	public LocalDate getOrderDate() {
		return orderDate;
	}

	public void setOrderDate(LocalDate orderDate) {
		this.orderDate = orderDate;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public double getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(double totalAmount) {
		this.totalAmount = totalAmount;
	}

	public List<OrderItem> getItems() {
		return items;
	}

	public void setItems(List<OrderItem> items) {
		this.items = items;
	}
}
