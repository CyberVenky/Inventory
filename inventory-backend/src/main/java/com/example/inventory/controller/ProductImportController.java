package com.example.inventory.controller;

import com.example.inventory.model.Product;
import com.example.inventory.repository.ProductRepository;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductImportController {

  private final ProductRepository productRepository;

  public ProductImportController(ProductRepository productRepository) {
    this.productRepository = productRepository;
  }

  @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<?> importProducts(@RequestParam("file") MultipartFile file) {
    if (file == null || file.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is required");
    String filename = StringUtils.cleanPath(file.getOriginalFilename());
    final int MAX_ROWS = 5000;
    try {
      int created = 0; int updated = 0; int skipped = 0;
      List<String> errors = new ArrayList<>();
      int rows = 0;
      if (filename.endsWith(".csv") || (file.getContentType() != null && file.getContentType().contains("csv"))) {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
          String header = br.readLine();
          if (header == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Empty file");
          String[] cols = header.split(",");
          boolean hasSku = false;
          for (String c : cols) if (c.trim().equalsIgnoreCase("sku")) hasSku = true;
          if (!hasSku) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing required header 'sku'");
          String line;
          while ((line = br.readLine()) != null) {
            rows++;
            if (rows > MAX_ROWS) throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "File has too many rows");
            try {
              String[] parts = line.split(",");
              String sku = parts.length > 0 ? parts[0].trim() : null;
              String name = parts.length > 1 ? parts[1].trim() : null;
              String priceStr = parts.length > 2 ? parts[2].trim() : "0";
              Integer qty = parts.length > 3 && !parts[3].trim().isEmpty() ? Integer.valueOf(parts[3].trim()) : 0;
              if (sku == null || sku.isEmpty()) { skipped++; continue; }
              Product existing = productRepository.findBySku(sku).orElse(null);
              if (existing != null) {
                // update basic fields
                existing.setName(name != null && !name.isEmpty() ? name : existing.getName());
                existing.setPrice(new BigDecimal(priceStr));
                existing.setQuantity(qty);
                productRepository.save(existing);
                updated++;
              } else {
                Product p = new Product();
                p.setSku(sku);
                p.setName(name);
                p.setPrice(new BigDecimal(priceStr));
                p.setQuantity(qty);
                productRepository.save(p);
                created++;
              }
            } catch (Exception ex) {
              errors.add("Row " + rows + ": " + ex.getMessage());
            }
          }
        }
      } else if (filename.endsWith(".xlsx") || (file.getContentType() != null && file.getContentType().contains("spreadsheetml"))) {
        try (Workbook wb = new XSSFWorkbook(file.getInputStream())) {
          Sheet s = wb.getSheetAt(0);
          Row header = s.getRow(0);
          if (header == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Empty sheet");
          boolean hasSku = false;
          for (int i = 0; i < header.getLastCellNum(); i++) if (header.getCell(i) != null && "sku".equalsIgnoreCase(header.getCell(i).getStringCellValue().trim())) hasSku = true;
          if (!hasSku) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing required header 'sku'");
          for (int r = 1; r <= s.getLastRowNum(); r++) {
            rows++;
            if (rows > MAX_ROWS) throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "File has too many rows");
            Row row = s.getRow(r);
            if (row == null) { skipped++; continue; }
            try {
              String sku = row.getCell(0) != null ? row.getCell(0).getStringCellValue().trim() : null;
              if (sku == null || sku.isEmpty()) { skipped++; continue; }
              String name = row.getCell(1) != null ? row.getCell(1).getStringCellValue().trim() : null;
              double price = row.getCell(2) != null ? row.getCell(2).getNumericCellValue() : 0.0;
              int qty = row.getCell(3) != null ? (int) row.getCell(3).getNumericCellValue() : 0;
              Product existing = productRepository.findBySku(sku).orElse(null);
              if (existing != null) {
                existing.setName(name != null && !name.isEmpty() ? name : existing.getName());
                existing.setPrice(BigDecimal.valueOf(price));
                existing.setQuantity(qty);
                productRepository.save(existing);
                updated++;
              } else {
                Product p = new Product();
                p.setSku(sku);
                p.setName(name);
                p.setPrice(BigDecimal.valueOf(price));
                p.setQuantity(qty);
                productRepository.save(p);
                created++;
              }
            } catch (Exception ex) {
              errors.add("Row " + rows + ": " + ex.getMessage());
            }
          }
        }
      } else {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported file type");
      }
      return ResponseEntity.ok().body(java.util.Map.of("created", created, "updated", updated, "skipped", skipped, "errors", errors));
    } catch (ResponseStatusException e) {
      throw e;
    } catch (Exception e) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
    }
  }
}
