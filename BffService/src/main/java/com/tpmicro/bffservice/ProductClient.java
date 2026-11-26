package com.tpmicro.bffservice;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/** TP4 section 7.3 : client Feign du BFF vers le micro-service Produits. */
@FeignClient(name = "product-service")
public interface ProductClient {

	@GetMapping("/produits")
	List<Product> getProducts();

	@GetMapping("/produits/{id}")
	Product getProduct(@PathVariable Long id);

	/** Endpoint batch exploite par le DataLoader : 1 requete pour N produits. */
	@PostMapping("/produits/batch")
	List<Product> getProductsBatch(@RequestBody List<Long> productIds);

	@PostMapping("/produits")
	Product createProduct(@RequestBody ProductInput input);
}
