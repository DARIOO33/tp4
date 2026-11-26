package com.tpmicro.orderservice;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Logique metier des commandes.
 * Point cle du TP4 (section 4.1) : avant de valider une commande on recupere
 * TOUS les produits concernes en UN SEUL appel batch, au lieu de N appels HTTP.
 */
@Service
public class OrderBusinessService {

	private final OrderRepository orderRepository;
	private final ProductClient productClient;

	public OrderBusinessService(OrderRepository orderRepository, ProductClient productClient) {
		this.orderRepository = orderRepository;
		this.productClient = productClient;
	}

	public List<Order> findAll() {
		return orderRepository.findAll();
	}

	public Order findById(Long id) {
		return orderRepository.findById(id).orElse(null);
	}

	public List<Order> findByCustomer(Long customerId) {
		return orderRepository.findByCustomerId(customerId);
	}

	@Transactional
	public Order create(OrderRequest request) {
		if (request.items() == null || request.items().isEmpty()) {
			throw new IllegalArgumentException("Une commande doit contenir au moins un article");
		}

		// 1. UN SEUL appel batch vers ProductService pour tous les produits de la commande
		List<Long> ids = request.items().stream().map(OrderRequest.Item::productId).distinct().toList();
		Map<Long, ProductDTO> produits = productClient.getProductsBatch(ids).stream()
				.collect(Collectors.toMap(ProductDTO::id, Function.identity()));

		// 2. Validation : existence et disponibilite du stock
		for (OrderRequest.Item item : request.items()) {
			ProductDTO p = produits.get(item.productId());
			if (p == null) {
				throw new IllegalArgumentException("Produit inconnu : " + item.productId());
			}
			if (item.quantity() <= 0) {
				throw new IllegalArgumentException("Quantite invalide pour le produit " + item.productId());
			}
			if (p.stock() < item.quantity()) {
				throw new IllegalArgumentException(
						"Stock insuffisant pour " + p.name() + " (demande " + item.quantity() + ", dispo " + p.stock() + ")");
			}
		}

		// 3. Construction de la commande, prix unitaires repris de l'API Produits
		Order order = new Order(request.customerId());
		for (OrderRequest.Item item : request.items()) {
			ProductDTO p = produits.get(item.productId());
			order.addItem(new OrderItem(p.id(), item.quantity(), p.price()));
		}
		order.recomputeTotal();
		order.setStatus("VALIDATED");

		return orderRepository.save(order);
	}

	@Transactional
	public Order updateStatus(Long id, String status) {
		Order order = orderRepository.findById(id).orElse(null);
		if (order == null) {
			return null;
		}
		order.setStatus(status);
		return orderRepository.save(order);
	}

	@Transactional
	public boolean delete(Long id) {
		if (!orderRepository.existsById(id)) {
			return false;
		}
		orderRepository.deleteById(id);
		return true;
	}
}
