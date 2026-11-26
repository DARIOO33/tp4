package com.tpmicro.productservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ProductRestService {

	@Autowired
	private ProductRepository productRepository;

	@Value("${server.port:8080}") // 8080 if no --server.port argument is given
	private String port;

	@Value("${vglobale}") // from myConfig/application.properties (shared)
	private String globale;

	@Value("${sujet}") // from myConfig/product-service.properties
	private String sujet;

	// Shows which instance answered (useful to see the load balancing)
	@GetMapping("/messages")
	public String tellMe() {
		return "c'est l'instance du " + port + " qui a répondu ! : sujet = " + sujet + " : globale = " + globale;
	}

	// ----- CRUD -----

	@GetMapping("/produits")
	public Iterable<Product> getProducts() {
		return productRepository.findAll();
	}

	@GetMapping("/produits/{id}")
	public ResponseEntity<Product> getProduct(@PathVariable Long id) {
		return productRepository.findById(id)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	@PostMapping("/produits")
	public Product addProduct(@RequestBody Product product) {
		product.setId(null); // let the database generate the id
		return productRepository.save(product);
	}

	@PutMapping("/produits/{id}")
	public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product product) {
		if (!productRepository.existsById(id)) {
			return ResponseEntity.notFound().build();
		}
		product.setId(id);
		return ResponseEntity.ok(productRepository.save(product));
	}

	@DeleteMapping("/produits/{id}")
	public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
		if (!productRepository.existsById(id)) {
			return ResponseEntity.notFound().build();
		}
		productRepository.deleteById(id);
		return ResponseEntity.noContent().build();
	}

	// ----- TP4 : endpoint BATCH (section 6.2) -----
	// POST car le corps JSON porte la liste d'IDs : pas de limite de longueur d'URL.
	// Consomme par OrderService (validation d'une commande) et par le BFF (DataLoader).
	@PostMapping("/produits/batch")
	public ResponseEntity<List<Product>> getProductsBatch(@RequestBody List<Long> productIds) {
		return ResponseEntity.ok(productRepository.findAllById(productIds));
	}
}
