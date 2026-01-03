package com.example.inventory.controller;

import com.example.inventory.dto.CreateInvoiceRequest;
import com.example.inventory.dto.InvoiceResponse;
import com.example.inventory.model.Invoice;
import com.example.inventory.service.InvoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    @Autowired
    private InvoiceService invoiceService;

    @Autowired
    private com.example.inventory.service.InvoicePdfService invoicePdfService;
    @Autowired
    private com.example.inventory.service.InvoiceExportService invoiceExportService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<InvoiceResponse> create(@Valid @RequestBody CreateInvoiceRequest req, Authentication auth) {
        String username = auth.getName();
        Invoice inv = invoiceService.createInvoice(req, username);
        InvoiceResponse resp = new InvoiceResponse(inv.getId(), inv.getInvoiceNumber(), inv.getInvoiceDate(), inv.getSubtotal(), inv.getTotalGst(), inv.getDiscountAmount(), inv.getTotalAmount(), inv.getStatus(), inv.getCreatedAt(), null);
        return ResponseEntity.ok(resp);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<org.springframework.data.domain.Page<com.example.inventory.dto.InvoiceResponse>> list(org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) @RequestParam(required = false) java.time.LocalDate start,
                                                                                                                            org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) @RequestParam(required = false) java.time.LocalDate end,
                                                                                                                            org.springframework.data.domain.Pageable pageable) {
        var page = invoiceService.list(start, end, pageable);
        var resp = page.map(inv -> new com.example.inventory.dto.InvoiceResponse(inv.getId(), inv.getInvoiceNumber(), inv.getInvoiceDate(), inv.getSubtotal(), inv.getTotalGst(), inv.getDiscountAmount(), inv.getTotalAmount(), inv.getStatus(), inv.getCreatedAt(), null));
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<com.example.inventory.dto.InvoiceDetailResponse> getDetail(@PathVariable Long id) {
        return ResponseEntity.ok(invoiceService.getDetail(id));
    }

    @GetMapping("/{id}/pdf")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<byte[]> pdf(@PathVariable Long id) {
        var det = invoiceService.getDetail(id);
        var bytes = invoicePdfService.generatePdf(det);
        return ResponseEntity.ok().header("Content-Type", "application/pdf").body(bytes);
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<?> cancel(@PathVariable Long id, Authentication auth) {
        var inv = invoiceService.cancelInvoice(id, auth.getName());
        return ResponseEntity.ok("Cancelled: " + inv.getInvoiceNumber());
    }

    @PostMapping("/{id}/return")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<?> returns(@PathVariable Long id, @RequestBody java.util.List<com.example.inventory.dto.InvoiceItemRequest> returns, Authentication auth) {
        var ret = invoiceService.returnItems(id, returns, auth.getName());
        return ResponseEntity.ok("Return created: " + ret.getInvoiceNumber());
    }

    @GetMapping("/export")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<byte[]> export(@org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) @RequestParam(required = false) java.time.LocalDate start,
                                         @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) @RequestParam(required = false) java.time.LocalDate end) {
        byte[] csv = invoiceExportService.exportCsv(start, end);
        return ResponseEntity.ok().header("Content-Type", "text/csv").header("Content-Disposition", "attachment; filename=invoice-export.csv").body(csv);
    }
}
