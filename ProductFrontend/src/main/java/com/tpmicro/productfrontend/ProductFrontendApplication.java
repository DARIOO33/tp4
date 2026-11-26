package com.tpmicro.productfrontend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
@EnableDiscoveryClient
public class ProductFrontendApplication {

	public static void main(String[] args) {
		SpringApplication.run(ProductFrontendApplication.class, args);
	}

	/**
	 * TP4 section 4.2.A : ce front-end dialogue directement avec l'API REST
	 * Produits via RestTemplate. @LoadBalanced permet d'ecrire
	 * http://product-service/... : Eureka resout le nom et repartit la charge
	 * sur les instances 8080 / 8081 / 8082.
	 */
	@Bean
	@LoadBalanced
	public RestTemplate restTemplate() {
		return new RestTemplate();
	}
}
