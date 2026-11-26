package com.tpmicro.productfrontend;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

/**
 * Front-end Thymeleaf des produits.
 * Le chemin de base /app/products correspond a la route product-frontend-route
 * declaree sur la gateway (TP4 section 9).
 */
@Controller
@RequestMapping("/app/products")
public class ProductWebController {

	/** Nom logique du service dans Eureka : aucune URL ni port en dur. */
	private static final String API = "http://product-service/produits";

	/** Gateway URL, served by the ConfigService : no port hardcoded here. */
	@Value("${app.gateway-url:http://localhost:9999}")
	private String gatewayUrl;

	private final RestTemplate restTemplate;

	public ProductWebController(RestTemplate restTemplate) {
		this.restTemplate = restTemplate;
	}

	@GetMapping
	public String list(Model model) {
		try {
			Product[] produits = restTemplate.getForObject(API, Product[].class);
			model.addAttribute("produits", produits == null ? List.of() : Arrays.asList(produits));
		} catch (RestClientException e) {
			model.addAttribute("produits", List.of());
			model.addAttribute("erreur", "API Produits injoignable : " + e.getMessage());
		}
		model.addAttribute("product", new Product());
		model.addAttribute("gatewayUrl", gatewayUrl);
		return "products-list";
	}

	@PostMapping
	public String create(@ModelAttribute Product product) {
		restTemplate.postForObject(API, product, Product.class);
		return "redirect:/app/products";
	}

	@GetMapping("/{id}/edit")
	public String editForm(@PathVariable Long id, Model model) {
		model.addAttribute("product", restTemplate.getForObject(API + "/" + id, Product.class));
		model.addAttribute("edition", true);
		return "product-form";
	}

	@PostMapping("/{id}")
	public String update(@PathVariable Long id, @ModelAttribute Product product) {
		restTemplate.put(API + "/" + id, product);
		return "redirect:/app/products";
	}

	@PostMapping("/{id}/delete")
	public String delete(@PathVariable Long id) {
		restTemplate.delete(API + "/" + id);
		return "redirect:/app/products";
	}
}
