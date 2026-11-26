package com.tpmicro.orderservice;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/orders")
public class OrderRestService {

	private final OrderBusinessService service;

	public OrderRestService(OrderBusinessService service) {
		this.service = service;
	}


	/** GET /orders  ou  GET /orders?customerId=1 */
	@GetMapping
	public List<Order> getOrders(@RequestParam(required = false) Long customerId) {
		return customerId == null ? service.findAll() : service.findByCustomer(customerId);
	}

	@GetMapping("/{id}")
	public ResponseEntity<Order> getOrder(@PathVariable Long id) {
		Order order = service.findById(id);
		return order == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(order);
	}

	@PostMapping
	public ResponseEntity<?> createOrder(@RequestBody OrderRequest request) {
		try {
			return ResponseEntity.ok(service.create(request));
		} catch (IllegalArgumentException e) {
			// Commande refusee : produit inconnu, quantite ou stock invalide
			return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
		}
	}

	// PUT et PATCH : le client HTTP par defaut de Feign (HttpURLConnection) ne
	// supporte pas PATCH, le BFF appelle donc en PUT.
	@RequestMapping(value = "/{id}/status", method = { RequestMethod.PUT, RequestMethod.PATCH })
	public ResponseEntity<Order> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
		Order order = service.updateStatus(id, body.get("status"));
		return order == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(order);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
		return service.delete(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
	}
}
