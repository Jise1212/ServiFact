package com.serviwebfact.service;

import com.serviwebfact.model.Producto;
import com.serviwebfact.repository.ProductoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductoService {
    
    @Autowired
    private ProductoRepository productoRepository;

    public List<Producto> findAll() {
        return productoRepository.findAll();
    }

    public Producto findById(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado con ID: " + id));
    }

    public Producto save(Producto producto) {
        if (producto.getId() != null && productoRepository.existsById(producto.getId())) {
            throw new IllegalArgumentException("El producto ya existe");
        }
        if (productoRepository.existsByCodigo(producto.getCodigo())) {
            throw new IllegalArgumentException("Ya existe un producto con ese código");
        }
        return productoRepository.save(producto);
    }

    public Producto update(Long id, Producto producto) {
        Producto existingProducto = findById(id);
        producto.setId(id);
        if (!existingProducto.getCodigo().equals(producto.getCodigo()) 
            && productoRepository.existsByCodigo(producto.getCodigo())) {
            throw new IllegalArgumentException("Ya existe un producto con ese código");
        }
        return productoRepository.save(producto);
    }

    public void delete(Long id) {
        if (!productoRepository.existsById(id)) {
            throw new EntityNotFoundException("Producto no encontrado con ID: " + id);
        }
        productoRepository.deleteById(id);
    }

    public void actualizarStock(Long id, int cantidad) {
        Producto producto = findById(id);
        if (producto.getStock() + cantidad < 0) {
            throw new IllegalArgumentException("Stock insuficiente");
        }
        producto.setStock(producto.getStock() + cantidad);
        productoRepository.save(producto);
    }
}