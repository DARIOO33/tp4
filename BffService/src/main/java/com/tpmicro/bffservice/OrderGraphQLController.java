package com.tpmicro.bffservice;

import org.dataloader.DataLoader;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Resolveurs (DataFetchers) du BFF. Chaque champ racine delegue aux API REST
 * des micro-services via Feign ; le champ enrichi OrderItem.product passe par
 * le DataLoader pour eviter le probleme N+1.
 */
@Controller
public class OrderGraphQLController {

	private final ProductClient productClient;
	private final OrderClient orderClient;

	public OrderGraphQLController(ProductClient productClient, OrderClient orderClient) {
		this.productClient = productClient;
		this.orderClient = orderClient;
	}

	// ---------------- QUERIES ----------------

	@QueryMapping
	public List<Product> products() {
		return productClient.getProducts();
	}

	@QueryMapping
	public Product productById(@Argument Long id) {
		return productClient.getProduct(id);
	}

	@QueryMapping
	public List<Order> orders() {
		return orderClient.getOrders();
	}

	@QueryMapping
	public Order orderById(@Argument Long id) {
		return orderClient.getOrder(id);
	}

	@QueryMapping
	public List<Order> ordersByCustomer(@Argument Long customerId) {
		return orderClient.getOrdersByCustomer(customerId);
	}

	// ---------------- MUTATIONS ----------------

	@MutationMapping
	public Product createProduct(@Argument ProductInput input) {
		return productClient.createProduct(input);
	}

	@MutationMapping
	public Order createOrder(@Argument OrderInput input) {
		return orderClient.createOrder(input);
	}

	@MutationMapping
	public Order updateOrderStatus(@Argument Long id, @Argument String status) {
		return orderClient.updateStatus(id, Map.of("status", status));
	}

	// ---------------- CHAMP ENRICHI (TP4 section 7.4) ----------------

	/**
	 * Resout le champ 'product' de chaque 'OrderItem' sans faire de N+1 :
	 * au lieu d'un appel HTTP synchrone par ligne, on delegue au DataLoader qui
	 * regroupe tous les productId de la requete en un seul lot.
	 */
	@SchemaMapping(typeName = "OrderItem", field = "product")
	public CompletableFuture<Product> product(OrderItem orderItem, DataLoader<Long, Product> loader) {
		return loader.load(orderItem.productId());
	}
}
