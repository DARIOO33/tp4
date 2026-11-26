package com.tpmicro.bffservice;

/** Type Product du schema, alimente par product-service. */
public record Product(Long id, String name, String description, double price, int stock) {
}
