package com.tpmicro.bffservice;

import org.dataloader.BatchLoaderEnvironment;
import org.springframework.context.annotation.Configuration;
import org.springframework.graphql.execution.BatchLoaderRegistry;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * TP4 section 7.5 : enregistrement du DataLoader.
 *
 * C'est le coeur de l'anti N+1 : quelle que soit la requete GraphQL, tous les
 * productId rencontres dans la reponse sont collectes puis resolus par UN SEUL
 * appel POST /produits/batch.
 *
 * Note : on injecte le BatchLoaderRegistry fourni par Spring for GraphQL au
 * lieu d'en declarer un @Bean (un @Bean qui s'injecte lui-meme ne se cablerait
 * pas). L'API attend un Mono ; comme Feign est bloquant on le deporte sur
 * boundedElastic pour ne pas bloquer la boucle reactive.
 */
@Configuration
public class GraphQLLoaderConfig {

	public GraphQLLoaderConfig(BatchLoaderRegistry registry, ProductClient productClient) {
		registry.forTypePair(Long.class, Product.class)
				.registerMappedBatchLoader((Set<Long> productIds, BatchLoaderEnvironment env) ->
						Mono.fromCallable(() -> {
									// 1. Appel batch unique via REST
									List<Product> products = productClient.getProductsBatch(List.copyOf(productIds));
									// 2. Map<ID, Product> pour que le DataLoader associe chaque cle a son produit
									return products.stream()
											.collect(Collectors.toMap(Product::id, Function.identity()));
								})
								.subscribeOn(Schedulers.boundedElastic())
								.defaultIfEmpty(Map.of()));
	}
}
