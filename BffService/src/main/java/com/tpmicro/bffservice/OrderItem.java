package com.tpmicro.bffservice;

/**
 * Type OrderItem du schema. Le champ 'product' n'est PAS present ici :
 * il est resolu a la demande par OrderGraphQLController via le DataLoader.
 */
public record OrderItem(Long id, Long productId, int quantity, double unitPrice) {
}
