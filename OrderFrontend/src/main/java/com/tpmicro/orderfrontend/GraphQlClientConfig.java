package com.tpmicro.orderfrontend;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.graphql.client.HttpGraphQlClient;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * TP4 section 8.1 : client vers le BFF GraphQL.
 * L'URL vient de spring.graphql.client.url, servie par le ConfigService.
 * On declare le bean nous-memes car ce module n'embarque pas
 * spring-boot-starter-graphql (qui tenterait de demarrer un serveur GraphQL
 * et echouerait faute de schema).
 */
@Configuration
public class GraphQlClientConfig {

	@Bean
	public HttpGraphQlClient httpGraphQlClient(
			WebClient.Builder builder,
			@Value("${spring.graphql.client.url:http://localhost:8084/graphql}") String url) {
		return HttpGraphQlClient.builder(builder.baseUrl(url).build()).build();
	}
}
