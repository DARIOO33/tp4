package com.tpmicro.productservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.stream.Stream;

@Component
class DummyDataCLR implements CommandLineRunner {

	@Autowired
	private ProductRepository productRepository;

	@Override
	public void run(String... strings) throws Exception {
		// Les 3 produits du TP3, enrichis des champs price / stock du TP4
		Stream.of(
				new Product("Pencil", "Crayon HB en bois", 1.20, 500),
				new Product("Book", "Cahier 200 pages", 4.50, 120),
				new Product("Eraser", "Gomme blanche", 0.80, 300),
				new Product("Clavier Gamer", "Clavier mecanique RGB", 49.99, 25),
				new Product("Souris Sans Fil", "Souris optique 1600 dpi", 29.99, 40))
				.forEach(productRepository::save);

		productRepository.findAll().forEach(p -> System.out.println(p.getId() + " - " + p.getName()));
	}
}
