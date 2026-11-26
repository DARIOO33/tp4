package com.tpmicro.bffservice;

/** input ProductInput de la mutation createProduct. */
public record ProductInput(String name, String description, double price, int stock) {
}
