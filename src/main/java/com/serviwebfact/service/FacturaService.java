package com.serviwebfact.service;

import com.serviwebfact.model.Factura;
import com.serviwebfact.model.DetalleFactura;
import com.serviwebfact.model.Producto;
import com.serviwebfact.repository.FacturaRepository;
import com.serviwebfact.repository.ProductoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class FacturaService {
    
    @Autowired
    private FacturaRepository facturaRepository;
    
    @Autowired
    private ProductoService productoService;

    public List<Factura> findAll() {
        return facturaRepository.findAll();
    }

    public Factura findById(Long id) {
        return facturaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Factura no encontrada con ID: " + id));
    }

    public Factura save(Factura factura) {
        if (factura.getId() != null && facturaRepository.existsById(factura.getId())) {
            throw new IllegalArgumentException("La factura ya existe");
        }
        
        if (factura.getCliente() == null || factura.getCliente().getId() == null) {
            throw new IllegalArgumentException("El cliente es requerido");
        }

        if (factura.getDetalles() == null || factura.getDetalles().isEmpty()) {
            throw new IllegalArgumentException("La factura debe tener al menos un detalle");
        }
        
        try {
            // Validar y actualizar stock de productos
            for (DetalleFactura detalle : factura.getDetalles()) {
                if (detalle.getProducto() == null || detalle.getProducto().getId() == null) {
                    throw new IllegalArgumentException("Producto no especificado en uno de los detalles");
                }
                
                detalle.setFactura(factura);
                // Establecer el precio unitario desde el producto
                Producto producto = productoService.findById(detalle.getProducto().getId());
                detalle.setPrecioUnitario(producto.getPrecio());
                detalle.calcularSubtotal();
                productoService.actualizarStock(detalle.getProducto().getId(), -detalle.getCantidad());
            }
            
            factura.calcularTotal();
            return facturaRepository.save(factura);
        } catch (EntityNotFoundException e) {
            throw new IllegalArgumentException("Error al procesar la factura: " + e.getMessage());
        }
    }

    public Factura update(Long id, Factura factura) {
        Factura existingFactura = findById(id);
        factura.setId(id);
        
        // Revertir el stock anterior
        for (DetalleFactura detalle : existingFactura.getDetalles()) {
            productoService.actualizarStock(detalle.getProducto().getId(), detalle.getCantidad());
        }
        
        // Actualizar con el nuevo stock
        for (DetalleFactura detalle : factura.getDetalles()) {
            detalle.setFactura(factura);
            productoService.actualizarStock(detalle.getProducto().getId(), -detalle.getCantidad());
        }
        
        factura.calcularTotal();
        return facturaRepository.save(factura);
    }

    public void delete(Long id) {
        Factura factura = findById(id);
        
        // Revertir el stock
        for (DetalleFactura detalle : factura.getDetalles()) {
            productoService.actualizarStock(detalle.getProducto().getId(), detalle.getCantidad());
        }
        
        facturaRepository.deleteById(id);
    }
}