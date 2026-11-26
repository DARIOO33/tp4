package com.tpmicro.bffservice;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/** Client Feign du BFF vers le micro-service Commandes. */
@FeignClient(name = "order-service")
public interface OrderClient {

	@GetMapping("/orders")
	List<Order> getOrders();

	@GetMapping("/orders/{id}")
	Order getOrder(@PathVariable Long id);

	@GetMapping("/orders")
	List<Order> getOrdersByCustomer(@RequestParam("customerId") Long customerId);

	@PostMapping("/orders")
	Order createOrder(@RequestBody OrderInput input);

	// PUT (et pas PATCH) : HttpURLConnection, client par defaut de Feign, rejette PATCH.
	@PutMapping("/orders/{id}/status")
	Order updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body);
}
