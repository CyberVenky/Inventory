package com.example.inventory.controller;

import com.example.inventory.InventoryBackendApplication;
import com.example.inventory.model.Product;
import com.example.inventory.repository.ProductRepository;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import java.io.ByteArrayOutputStream;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class ProductControllerIntegrationTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ProductRepository productRepository;

  @Test
  public void uploadProducts_createsProduct() throws Exception {
    MockMultipartFile file = new MockMultipartFile("file", "products.csv", "text/csv", "sku,name,price,quantity\nSKU-001,Test Product,10.0,3".getBytes());
    mockMvc.perform(multipart("/api/products/import").file(file)).andExpect(status().isOk());
    Optional<Product> p = productRepository.findBySku("SKU-001");
    assertThat(p).isPresent();
    assertThat(p.get().getName()).isEqualTo("Test Product");
  }

  @Test
  public void uploadProducts_updatesExistingProduct() throws Exception {
    Product existing = new Product();
    existing.setSku("SKU-UPD");
    existing.setName("Old Name");
    existing.setPrice(new java.math.BigDecimal("5.00"));
    existing.setQuantity(1);
    productRepository.save(existing);

    MockMultipartFile f = new MockMultipartFile("file", "products.csv", "text/csv", "sku,name,price,quantity\nSKU-UPD,New Name,12.5,4".getBytes());
    mockMvc.perform(multipart("/api/products/import").file(f)).andExpect(status().isOk());
    Optional<Product> p = productRepository.findBySku("SKU-UPD");
    assertThat(p).isPresent();
    assertThat(p.get().getName()).isEqualTo("New Name");
    assertThat(p.get().getPrice()).isEqualByComparingTo(new java.math.BigDecimal("12.5"));
    assertThat(p.get().getQuantity()).isEqualTo(4);
  }

  @Test
  public void uploadProducts_tooManyRows_returns413() throws Exception {
    StringBuilder sb = new StringBuilder();
    sb.append("sku,name,price,quantity\n");
    for (int i = 0; i < 6000; i++) sb.append("SKU-" + i + ",P," + i + ",1\n");
    MockMultipartFile file = new MockMultipartFile("file", "big.csv", "text/csv", sb.toString().getBytes());
    mockMvc.perform(multipart("/api/products/import").file(file)).andExpect(status().isPayloadTooLarge());
  }

  @Test
  public void uploadProducts_badHeaders_returnsBadRequest() throws Exception {
    MockMultipartFile file = new MockMultipartFile("file", "products.csv", "text/csv", "name,price\nTest,10.0".getBytes());
    mockMvc.perform(multipart("/api/products/import").file(file)).andExpect(status().isBadRequest());
  }

  @Test
  public void uploadProducts_excelAccepted() throws Exception {
    // create a simple xlsx in memory
    XSSFWorkbook wb = new XSSFWorkbook();
    var s = wb.createSheet("Sheet1");
    var header = s.createRow(0);
    header.createCell(0).setCellValue("sku");
    header.createCell(1).setCellValue("name");
    header.createCell(2).setCellValue("price");
    header.createCell(3).setCellValue("quantity");
    var r = s.createRow(1);
    r.createCell(0).setCellValue("EXL-001");
    r.createCell(1).setCellValue("Excel Product");
    r.createCell(2).setCellValue(15.5);
    r.createCell(3).setCellValue(2);
    ByteArrayOutputStream bos = new ByteArrayOutputStream();
    wb.write(bos);
    wb.close();

    MockMultipartFile file = new MockMultipartFile("file", "products.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", bos.toByteArray());
    mockMvc.perform(multipart("/api/products/import").file(file)).andExpect(status().isOk());
    Optional<Product> p = productRepository.findBySku("EXL-001");
    assertThat(p).isPresent();
    assertThat(p.get().getName()).isEqualTo("Excel Product");
  }
}
