package com.example.inventory.service;

import com.example.inventory.dto.CreateProductRequest;
import com.example.inventory.model.Product;
import com.example.inventory.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    public Page<Product> search(String q, Pageable pageable) {
        if (q == null || q.isBlank()) return productRepository.findAll(pageable);
        // search by name then sku
        Page<Product> byName = productRepository.findByNameContainingIgnoreCase(q, pageable);
        if (byName.hasContent()) return byName;
        return productRepository.findBySkuContainingIgnoreCase(q, pageable);
    }

    public Product getById(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));
    }

    @Transactional
    public Product create(CreateProductRequest req) {
        productRepository.findBySku(req.getSku()).ifPresent(p -> { throw new RuntimeException("SKU already exists"); });
        Product p = new Product();
        p.setName(req.getName());
        p.setCategory(req.getCategory());
        p.setSku(req.getSku());
        p.setCostPrice(req.getCostPrice());
        p.setSellingPrice(req.getSellingPrice());
        p.setGstPercent(req.getGstPercent());
        p.setStockQuantity(req.getStockQuantity());
        p.setReorderLevel(req.getReorderLevel() == null ? 0 : req.getReorderLevel());
        p.setStatus(req.getStatus() == null ? "ACTIVE" : req.getStatus());
        return productRepository.save(p);
    }

    @Transactional
    public Product update(Long id, CreateProductRequest req) {
        Product p = getById(id);
        if (!p.getSku().equals(req.getSku())) {
            productRepository.findBySku(req.getSku()).ifPresent(ex -> { throw new RuntimeException("SKU already exists"); });
            p.setSku(req.getSku());
        }
        p.setName(req.getName());
        p.setCategory(req.getCategory());
        p.setCostPrice(req.getCostPrice());
        p.setSellingPrice(req.getSellingPrice());
        p.setGstPercent(req.getGstPercent());
        p.setStockQuantity(req.getStockQuantity());
        p.setReorderLevel(req.getReorderLevel() == null ? 0 : req.getReorderLevel());
        p.setStatus(req.getStatus() == null ? "ACTIVE" : req.getStatus());
        return productRepository.save(p);
    }

    @Transactional
    public void delete(Long id) {
        Product p = getById(id);
        productRepository.delete(p);
    }

    // Bulk import - returns simple report lines
    @Transactional
    public List<String> importFromExcel(MultipartFile file) {
        List<String> report = new ArrayList<>();
        try (InputStream in = file.getInputStream()) {
            org.apache.poi.ss.usermodel.Workbook wb = org.apache.poi.ss.usermodel.WorkbookFactory.create(in);
            org.apache.poi.ss.usermodel.Sheet sheet = wb.getSheetAt(0);
            int rowNum = 0;
            for (org.apache.poi.ss.usermodel.Row row : sheet) {
                if (rowNum++ == 0) continue; // skip header
                try {
                    String name = getStringCell(row, 0);
                    String category = getStringCell(row, 1);
                    String sku = getStringCell(row, 2);
                    Double cost = getNumericCell(row, 3);
                    Double selling = getNumericCell(row, 4);
                    Double gst = getNumericCell(row, 5);
                    Integer stock = (int) getNumericCell(row, 6).doubleValue();
                    Integer reorder = (int) getNumericCell(row, 7).doubleValue();
                    String status = getStringCell(row, 8);
                    CreateProductRequest req = new CreateProductRequest();
                    req.setName(name);
                    req.setCategory(category);
                    req.setSku(sku);
                    req.setCostPrice(cost);
                    req.setSellingPrice(selling);
                    req.setGstPercent(gst);
                    req.setStockQuantity(stock);
                    req.setReorderLevel(reorder);
                    req.setStatus(status == null ? "ACTIVE" : status);
                    create(req);
                    report.add("Row " + rowNum + ": Imported SKU=" + sku);
                } catch (Exception e) {
                    report.add("Row " + rowNum + ": Error - " + e.getMessage());
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse Excel: " + e.getMessage());
        }
        return report;
    }

    private String getStringCell(org.apache.poi.ss.usermodel.Row row, int idx) {
        var c = row.getCell(idx);
        if (c == null) return null;
        c.setCellType(org.apache.poi.ss.usermodel.CellType.STRING);
        return c.getStringCellValue();
    }

    private Double getNumericCell(org.apache.poi.ss.usermodel.Row row, int idx) {
        var c = row.getCell(idx);
        if (c == null) return 0.0;
        if (c.getCellType() == org.apache.poi.ss.usermodel.CellType.NUMERIC) return c.getNumericCellValue();
        try { return Double.parseDouble(c.getStringCellValue()); } catch (Exception ex) { return 0.0; }
    }
}
