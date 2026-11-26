package com.tpmicro.orderservice;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * TP4 section 7.3 : client Feign vers le micro-service Produits.
 * name = nom logique du service tel qu'enregistre dans Eureka : pas d'URL en dur,
 * l'appel passe par le load balancer et profite donc des 3 instances du TP3.
 */
@FeignClient(name = "product-service")
public interface ProductClient {

	/** Un seul aller-retour HTTP pour N produits (cf. TP4 sections 3.1 et 4.1). */
	@PostMapping("/produits/batch")
	List<ProductDTO> getProductsBatch(@RequestBody List<Long> productIds);
}
