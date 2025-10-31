package com.serviwebfact.controller;

import com.serviwebfact.model.Factura;
import com.serviwebfact.service.FacturaService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/facturas")
@CrossOrigin(origins = "*")
public class FacturaController {
    
    private static final Logger logger = LoggerFactory.getLogger(FacturaController.class);
    
    @Autowired
    private FacturaService facturaService;

    @GetMapping
    public ResponseEntity<List<Factura>> getAllFacturas() {
        return ResponseEntity.ok(facturaService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Factura> getFacturaById(@PathVariable Long id) {
        return ResponseEntity.ok(facturaService.findById(id));
    }

    @PostMapping
    public ResponseEntity<?> createFactura(@Valid @RequestBody Factura factura) {
        try {
            logger.info("Recibiendo petición para crear factura");
            if (factura == null) {
                logger.error("La factura es null");
                return ResponseEntity.badRequest().body("La factura no puede ser null");
            }
            
            logger.info("Datos de la factura recibida: numeroFactura={}, clienteId={}, detalles={}",
                factura.getNumeroFactura(),
                factura.getCliente() != null ? factura.getCliente().getId() : "null",
                factura.getDetalles() != null ? factura.getDetalles().size() : "null");

            Factura nuevaFactura = facturaService.save(factura);
            logger.info("Factura creada exitosamente con ID: {}", nuevaFactura.getId());
            return new ResponseEntity<>(nuevaFactura, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            logger.error("Error de validación al crear factura: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            logger.error("Error interno al crear factura: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error interno al crear factura: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Factura> updateFactura(@PathVariable Long id, @Valid @RequestBody Factura factura) {
        return ResponseEntity.ok(facturaService.update(id, factura));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFactura(@PathVariable Long id) {
        facturaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}