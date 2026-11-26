package com.tpmicro.orderfrontend;

import org.springframework.graphql.client.HttpGraphQlClient;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * TP4 section 8.2 : front-end des commandes.
 *
 * Interet du montage : UNE seule requete GraphQL ramene les commandes, leurs
 * lignes ET le detail des produits. Le controleur ne fait donc jamais
 * 1 + N appels REST ; c'est le BFF qui regroupe tout via son DataLoader.
 *
 * Le chemin de base /app/orders correspond a la route order-frontend-route
 * declaree sur la gateway (TP4 section 9).
 */
@Controller
@RequestMapping("/app/orders")
public class OrderWebController {

	private final HttpGraphQlClient graphQlClient;

	public OrderWebController(HttpGraphQlClient graphQlClient) {
		this.graphQlClient = graphQlClient;
	}

	@GetMapping
	public String listOrders(Model model) {
		String document = """
				query GetAllOrders {
				  orders {
				    id
				    orderDate
				    status
				    totalAmount
				    items {
				      id
				      quantity
				      unitPrice
				      product {
				        name
				        price
				      }
				    }
				  }
				}
				""";
		try {
			List<OrderDTO> orders = this.graphQlClient.document(document)
					.retrieve("orders")
					.toEntityList(OrderDTO.class)
					.block();
			model.addAttribute("orders", orders == null ? List.of() : orders);
		} catch (RuntimeException e) {
			model.addAttribute("orders", List.of());
			model.addAttribute("erreur", "BFF GraphQL injoignable : " + e.getMessage());
		}
		return "orders-list";
	}
}
