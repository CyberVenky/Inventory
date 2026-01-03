package com.example.inventory.service;

import com.example.inventory.dto.CreateInvoiceRequest;
import com.example.inventory.dto.InvoiceItemRequest;
import com.example.inventory.model.Invoice;
import com.example.inventory.model.InvoiceItem;
import com.example.inventory.model.Product;
import com.example.inventory.model.User;
import com.example.inventory.repository.InvoiceItemRepository;
import com.example.inventory.repository.InvoiceRepository;
import com.example.inventory.repository.ProductRepository;
import com.example.inventory.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class InvoiceService {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private InvoiceItemRepository invoiceItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private UserRepository userRepository;

    // Simple invoice number generator (production: use sequence)
    private synchronized String nextInvoiceNumber() {
        return "INV-" + System.currentTimeMillis();
    }

    @Transactional
    public Invoice createInvoice(CreateInvoiceRequest req, String createdByUsername) {
        Invoice inv = new Invoice();
        inv.setInvoiceNumber(nextInvoiceNumber());
        inv.setDiscountAmount(req.getDiscountAmount() == null ? 0.0 : req.getDiscountAmount());
        User creator = userRepository.findByUsername(createdByUsername).orElseThrow(() -> new RuntimeException("User not found"));
        inv.setCreatedBy(creator);

        double subtotal = 0.0;
        double totalGst = 0.0;
        List<InvoiceItem> items = new ArrayList<>();

        // validate & reserve stock
        for (InvoiceItemRequest it : req.getItems()) {
            Product p = productRepository.findByIdForUpdate(it.getProductId()).orElseThrow(() -> new RuntimeException("Product not found"));
            if (p.getStockQuantity() < it.getQty()) {
                throw new RuntimeException("Insufficient stock for SKU=" + p.getSku());
            }
            // decrement stock using InventoryService (records movement)
            inventoryService.recordMovement(new com.example.inventory.dto.StockMovementRequest() {{ setProductId(p.getId()); setMovementType("OUT"); setQuantity(it.getQty()); setReferenceType("INVOICE"); }}, createdByUsername);

            double lineTotal = it.getQty() * it.getUnitPrice();
            double gst = (p.getGstPercent() == null ? 0.0 : p.getGstPercent()) * lineTotal / 100.0;
            subtotal += lineTotal;
            totalGst += gst;

            InvoiceItem ii = new InvoiceItem();
            ii.setProduct(p);
            ii.setQty(it.getQty());
            ii.setUnitPrice(it.getUnitPrice());
            ii.setGstPercent(p.getGstPercent());
            // split GST equally into CGST/SGST for simplicity
            ii.setCgstAmount(gst / 2.0);
            ii.setSgstAmount(gst / 2.0);
            ii.setTotalAmount(lineTotal + gst);
            ii.setInvoice(inv);
            items.add(ii);
        }

        inv.setSubtotal(subtotal);
        inv.setTotalGst(totalGst);
        inv.setTotalAmount(subtotal + totalGst - inv.getDiscountAmount());
        inv.setItems(new java.util.HashSet<>(items));

        Invoice saved = invoiceRepository.save(inv);
        invoiceItemRepository.saveAll(items);
        return saved;
    }

    @Transactional
    public Invoice cancelInvoice(Long id, String username) {
        Invoice inv = invoiceRepository.findById(id).orElseThrow(() -> new RuntimeException("Invoice not found"));
        if ("CANCELLED".equalsIgnoreCase(inv.getStatus())) throw new RuntimeException("Invoice already cancelled");
        // reverse stock for each item
        for (InvoiceItem ii : inv.getItems()) {
            inventoryService.recordMovement(new com.example.inventory.dto.StockMovementRequest() {{ setProductId(ii.getProduct().getId()); setMovementType("IN"); setQuantity(ii.getQty()); setReferenceType("INVOICE_CANCEL"); setReferenceId(inv.getId()); }}, username);
        }
        inv.setStatus("CANCELLED");
        return invoiceRepository.save(inv);
    }

    @Transactional
    public Invoice returnItems(Long id, java.util.List<com.example.inventory.dto.InvoiceItemRequest> returns, String username) {
        Invoice inv = invoiceRepository.findById(id).orElseThrow(() -> new RuntimeException("Invoice not found"));
        if ("CANCELLED".equalsIgnoreCase(inv.getStatus())) throw new RuntimeException("Invoice cancelled");
        // process returns: add stock and create a return invoice record
        Invoice ret = new Invoice();
        ret.setInvoiceNumber(nextInvoiceNumber() + "-RET");
        ret.setInvoiceDate(java.time.LocalDate.now());
        ret.setCreatedBy(userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found")));
        ret.setStatus("RETURNED");

        double subtotal = 0.0;
        double totalGst = 0.0;
        List<InvoiceItem> items = new ArrayList<>();
        for (var r : returns) {
            InvoiceItem original = inv.getItems().stream().filter(ii -> ii.getProduct().getId().equals(r.getProductId())).findFirst().orElseThrow(() -> new RuntimeException("Item not found in invoice"));
            int qty = Math.min(r.getQty(), original.getQty());
            // add stock back
            inventoryService.recordMovement(new com.example.inventory.dto.StockMovementRequest() {{ setProductId(original.getProduct().getId()); setMovementType("IN"); setQuantity(qty); setReferenceType("INVOICE_RETURN"); setReferenceId(inv.getId()); }}, username);

            double lineTotal = qty * original.getUnitPrice();
            double gst = (original.getGstPercent() == null ? 0.0 : original.getGstPercent()) * lineTotal / 100.0;
            subtotal += lineTotal;
            totalGst += gst;

            InvoiceItem ii = new InvoiceItem();
            ii.setProduct(original.getProduct());
            ii.setQty(qty);
            ii.setUnitPrice(original.getUnitPrice());
            ii.setGstPercent(original.getGstPercent());
            ii.setCgstAmount(gst / 2.0);
            ii.setSgstAmount(gst / 2.0);
            ii.setTotalAmount(-(lineTotal + gst)); // negative amounts for credit
            ii.setInvoice(ret);
            items.add(ii);
        }

        ret.setSubtotal(-subtotal);
        ret.setTotalGst(-totalGst);
        ret.setTotalAmount(-(subtotal + totalGst));
        ret.setItems(new java.util.HashSet<>(items));

        Invoice saved = invoiceRepository.save(ret);
        invoiceItemRepository.saveAll(items);
        return saved;
    }

    public Page<Invoice> list(LocalDate start, LocalDate end, Pageable pageable) {
        if (start != null && end != null) return invoiceRepository.findByInvoiceDateBetween(start, end, pageable);
        return invoiceRepository.findAll(pageable);
    }

    public InvoiceDetailResponse getDetail(Long id) {
        Invoice inv = invoiceRepository.findById(id).orElseThrow(() -> new RuntimeException("Invoice not found"));
        List<InvoiceDetailResponse.InvoiceItemDetail> items = inv.getItems().stream().map(ii -> new InvoiceDetailResponse.InvoiceItemDetail(ii.getId(), ii.getProduct() == null ? null : ii.getProduct().getId(), ii.getProduct() == null ? null : ii.getProduct().getName(), ii.getQty(), ii.getUnitPrice(), ii.getCgstAmount(), ii.getSgstAmount(), ii.getTotalAmount())).collect(java.util.stream.Collectors.toList());
        return new InvoiceDetailResponse(inv.getId(), inv.getInvoiceNumber(), inv.getInvoiceDate(), inv.getSubtotal(), inv.getTotalGst(), inv.getDiscountAmount(), inv.getTotalAmount(), inv.getStatus(), inv.getCreatedAt(), items);
    }
}
