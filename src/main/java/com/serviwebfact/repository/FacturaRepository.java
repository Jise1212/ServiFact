package com.serviwebfact.repository;

import com.serviwebfact.model.Factura;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FacturaRepository extends JpaRepository<Factura, Long> {
    boolean existsByNumeroFactura(String numeroFactura);
}