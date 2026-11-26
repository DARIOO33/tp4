package com.tpmicro.productservice;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * La methode findAllById(Iterable<Long> ids) utilisee par l'endpoint batch
 * est heritee automatiquement de JpaRepository (cf. TP4 section 6.1).
 */
public interface ProductRepository extends JpaRepository<Product, Long> {
}
