package com.example.inventory.service;

import com.example.inventory.model.Invoice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@Service
public class InvoiceExportService {

    @Autowired
    private InvoiceService invoiceService;

    public byte[] exportCsv(LocalDate start, LocalDate end) {
        var page = invoiceService.list(start, end, org.springframework.data.domain.PageRequest.of(0, Integer.MAX_VALUE));
        List<Invoice> invoices = page.getContent();
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream(); OutputStreamWriter w = new OutputStreamWriter(baos, StandardCharsets.UTF_8)) {
            w.write("InvoiceNumber,Date,Customer,Subtotal,TotalGST,Discount,Total,Status\n");
            for (Invoice inv : invoices) {
                String cust = inv.getCustomer() == null ? "" : inv.getCustomer().getName();
                w.write(String.format("%s,%s,%s,%.2f,%.2f,%.2f,%.2f,%s\n", inv.getInvoiceNumber(), inv.getInvoiceDate(), cust, inv.getSubtotal(), inv.getTotalGst(), inv.getDiscountAmount(), inv.getTotalAmount(), inv.getStatus()));
            }
            w.flush();
            return baos.toByteArray();
        } catch (Exception ex) {
            throw new RuntimeException("Failed to export CSV: " + ex.getMessage());
        }
    }
}
