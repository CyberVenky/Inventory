package com.example.inventory.service;

import com.example.inventory.dto.CreateInvoiceRequest;
import com.example.inventory.dto.InvoiceItemRequest;
import com.example.inventory.model.Product;
import com.example.inventory.model.User;
import com.example.inventory.repository.InvoiceRepository;
import com.example.inventory.repository.ProductRepository;
import com.example.inventory.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class InvoiceServiceTest {

    @Autowired
    private InvoiceService invoiceService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @BeforeEach
    public void setup() {
        productRepository.deleteAll();
        invoiceRepository.deleteAll();
        userRepository.deleteAll();
        User u = new User(); u.setUsername("testuser"); u.setPassword("x"); userRepository.save(u);
    }

    @Test
    @Transactional
    public void testCreateInvoice_decrementsStock() {
        Product p = new Product(); p.setName("P1"); p.setSku("SKU1"); p.setStockQuantity(10); p.setSellingPrice(100.0); p.setGstPercent(18.0); productRepository.save(p);
        InvoiceItemRequest it = new InvoiceItemRequest(); it.setProductId(p.getId()); it.setQty(2); it.setUnitPrice(100.0);
        CreateInvoiceRequest req = new CreateInvoiceRequest(); req.setItems(List.of(it));
        var inv = invoiceService.createInvoice(req, "testuser");
        assertNotNull(inv.getId());
        Product updated = productRepository.findById(p.getId()).orElseThrow();
        assertEquals(8, updated.getStockQuantity());
    }

    @Test
    @Transactional
    public void testCreateInvoice_insufficientStock_throws() {
        Product p = new Product(); p.setName("P1"); p.setSku("SKU1"); p.setStockQuantity(1); p.setSellingPrice(100.0); p.setGstPercent(18.0); productRepository.save(p);
        InvoiceItemRequest it = new InvoiceItemRequest(); it.setProductId(p.getId()); it.setQty(2); it.setUnitPrice(100.0);
        CreateInvoiceRequest req = new CreateInvoiceRequest(); req.setItems(List.of(it));
        Exception ex = assertThrows(RuntimeException.class, () -> invoiceService.createInvoice(req, "testuser"));
        assertTrue(ex.getMessage().contains("Insufficient stock"));
    }
}
