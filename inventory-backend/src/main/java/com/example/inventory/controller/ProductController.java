package com.example.inventory.controller;

import com.example.inventory.dto.CreateProductRequest;
import com.example.inventory.dto.ProductResponse;
import com.example.inventory.model.Product;
import com.example.inventory.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public ResponseEntity<Page<ProductResponse>> list(@RequestParam(required = false) String q, Pageable pageable) {
        Page<Product> p = productService.search(q, pageable);
        Page<ProductResponse> resp = p.map(prod -> new ProductResponse(prod.getId(), prod.getName(), prod.getCategory(), prod.getSku(), prod.getCostPrice(), prod.getSellingPrice(), prod.getGstPercent(), prod.getStockQuantity(), prod.getReorderLevel(), prod.getStatus()));
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> get(@PathVariable Long id) {
        Product p = productService.getById(id);
        return ResponseEntity.ok(new ProductResponse(p.getId(), p.getName(), p.getCategory(), p.getSku(), p.getCostPrice(), p.getSellingPrice(), p.getGstPercent(), p.getStockQuantity(), p.getReorderLevel(), p.getStatus()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody CreateProductRequest req) {
        Product p = productService.create(req);
        return ResponseEntity.ok(new ProductResponse(p.getId(), p.getName(), p.getCategory(), p.getSku(), p.getCostPrice(), p.getSellingPrice(), p.getGstPercent(), p.getStockQuantity(), p.getReorderLevel(), p.getStatus()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<ProductResponse> update(@PathVariable Long id, @Valid @RequestBody CreateProductRequest req) {
        Product p = productService.update(id, req);
        return ResponseEntity.ok(new ProductResponse(p.getId(), p.getName(), p.getCategory(), p.getSku(), p.getCostPrice(), p.getSellingPrice(), p.getGstPercent(), p.getStockQuantity(), p.getReorderLevel(), p.getStatus()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.ok("Deleted");
    }

    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<String>> importExcel(@RequestParam("file") MultipartFile file) {
        List<String> report = productService.importFromExcel(file);
        return ResponseEntity.ok(report);
    }
}
