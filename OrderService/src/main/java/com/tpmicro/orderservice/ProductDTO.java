package com.tpmicro.orderservice;

/**
 * Vue locale d'un produit telle que renvoyee par l'API Produits.
 * Un record suffit : cote commandes le produit est une donnee en lecture seule.
 */
public record ProductDTO(Long id, String name, String description, double price, int stock) {
}
