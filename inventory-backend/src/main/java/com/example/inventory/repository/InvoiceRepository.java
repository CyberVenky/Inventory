package com.example.inventory.repository;

import com.example.inventory.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
	Page<Invoice> findByInvoiceDateBetween(LocalDate start, LocalDate end, Pageable pageable);
	Optional<Invoice> findByInvoiceNumber(String invoiceNumber);
}
