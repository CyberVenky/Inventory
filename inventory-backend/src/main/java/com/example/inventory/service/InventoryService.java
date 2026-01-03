package com.example.inventory.service;

import com.example.inventory.dto.StockMovementRequest;
import com.example.inventory.model.Product;
import com.example.inventory.model.StockMovement;
import com.example.inventory.model.User;
import com.example.inventory.repository.ProductRepository;
import com.example.inventory.repository.StockMovementRepository;
import com.example.inventory.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class InventoryService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private StockMovementRepository stockMovementRepository;

    @Autowired
    private UserRepository userRepository;

    @Value("${inventory.allowNegativeStock:false}")
    private boolean allowNegativeStock;

    public Page<StockMovement> getMovements(Long productId, Pageable pageable) {
        if (productId == null) return stockMovementRepository.findAll(pageable);
        return stockMovementRepository.findByProductId(productId, pageable);
    }

    @Transactional
    public StockMovement recordMovement(StockMovementRequest req, String performedByUsername) {
        Product p = productRepository.findByIdForUpdate(req.getProductId()).orElseThrow(() -> new RuntimeException("Product not found"));

        int delta = req.getMovementType().equalsIgnoreCase("OUT") ? -req.getQuantity() : req.getQuantity();
        int newStock = p.getStockQuantity() + delta;
        if (!allowNegativeStock && newStock < 0) {
            throw new RuntimeException("Insufficient stock for product SKU=" + p.getSku());
        }

        p.setStockQuantity(newStock);
        productRepository.save(p);

        StockMovement m = new StockMovement();
        m.setProduct(p);
        m.setMovementType(req.getMovementType());
        m.setQuantity(req.getQuantity());
        m.setReferenceType(req.getReferenceType());
        m.setReferenceId(req.getReferenceId());
        m.setNotes(req.getNotes());
        if (performedByUsername != null) {
            Optional<User> u = userRepository.findByUsername(performedByUsername);
            u.ifPresent(m::setPerformedBy);
        }
        return stockMovementRepository.save(m);
    }
}
