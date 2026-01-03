package com.example.inventory.service;

import com.example.inventory.model.Invoice;
import com.example.inventory.model.InvoiceItem;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class InvoicePdfServiceTest {

  @Test
  public void generatePdf_basic() throws Exception {
    InvoicePdfService svc = new InvoicePdfService();
    Invoice inv = new Invoice();
    inv.setInvoiceNumber("INV-1001");
    inv.setCreatedAt(LocalDateTime.now());
    inv.setCustomerName("Test Customer");

    List<InvoiceItem> items = new ArrayList<>();
    InvoiceItem it = new InvoiceItem();
    it.setSku("SKU-1");
    it.setDescription("Test Product");
    it.setQuantity(2);
    it.setPrice(new BigDecimal("10.00"));
    items.add(it);
    inv.setItems(items);
    inv.setSubtotal(new BigDecimal("20.00"));
    inv.setGstTotal(new BigDecimal("3.60"));
    inv.setTotal(new BigDecimal("23.60"));

    byte[] pdf = svc.generateInvoicePdf(inv);
    assertThat(pdf).isNotNull();
    assertThat(pdf.length).isGreaterThan(1000);

    // verify it's a valid PDF
    PDDocument doc = PDDocument.load(new ByteArrayInputStream(pdf));
    assertThat(doc.getNumberOfPages()).isGreaterThanOrEqualTo(1);
    doc.close();
  }
}
