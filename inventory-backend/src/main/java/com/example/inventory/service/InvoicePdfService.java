package com.example.inventory.service;

import com.example.inventory.model.Invoice;
import com.example.inventory.model.InvoiceItem;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.List;

@Service
public class InvoicePdfService {

    public byte[] generateInvoicePdf(Invoice invoice) throws Exception {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            PDRectangle mediaBox = page.getMediaBox();
            float margin = 40;
            float yStart = mediaBox.getHeight() - margin;

            PDPageContentStream cs = new PDPageContentStream(doc, page);

            // Logo (if present)
            try {
                ClassPathResource res = new ClassPathResource("static/logo.png");
                if (res.exists()) {
                    try (InputStream is = res.getInputStream()) {
                        PDImageXObject img = PDImageXObject.createFromByteArray(doc, is.readAllBytes(), "logo");
                        float scale = Math.min(120f / img.getWidth(), 60f / img.getHeight());
                        cs.drawImage(img, margin, yStart - 60, img.getWidth() * scale, img.getHeight() * scale);
                    }
                }
            } catch (Exception e) {
                // non-fatal
            }

            // Header: Company and Invoice details
            cs.beginText();
            cs.setFont(PDType1Font.HELVETICA_BOLD, 14);
            cs.newLineAtOffset(margin + 140, yStart - 20);
            cs.showText("Your Company Name");
            cs.endText();

            cs.beginText();
            cs.setFont(PDType1Font.HELVETICA, 10);
            cs.newLineAtOffset(margin + 140, yStart - 40);
            cs.showText("Address Line 1 | Phone: 000-000-0000");
            cs.endText();

            cs.beginText();
            cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
            cs.newLineAtOffset(mediaBox.getWidth() - margin - 200, yStart - 20);
            cs.showText("Invoice #: " + (invoice.getInvoiceNumber() != null ? invoice.getInvoiceNumber() : ""));
            cs.endText();

            cs.beginText();
            cs.setFont(PDType1Font.HELVETICA, 10);
            cs.newLineAtOffset(mediaBox.getWidth() - margin - 200, yStart - 40);
            cs.showText("Date: " + (invoice.getCreatedAt() != null ? invoice.getCreatedAt().toString() : ""));
            cs.endText();

            // Customer block
            float y = yStart - 100;
            cs.addRect(margin, y - 5, mediaBox.getWidth() - margin * 2, 40);
            cs.stroke();
            cs.beginText();
            cs.setFont(PDType1Font.HELVETICA_BOLD, 11);
            cs.newLineAtOffset(margin + 5, y + 25);
            cs.showText("Bill To:");
            cs.endText();

            cs.beginText();
            cs.setFont(PDType1Font.HELVETICA, 10);
            cs.newLineAtOffset(margin + 60, y + 25);
            cs.showText(invoice.getCustomerName() != null ? invoice.getCustomerName() : "");
            cs.endText();

            // Items table header
            float tableY = y - 20;
            cs.beginText();
            cs.setFont(PDType1Font.HELVETICA_BOLD, 10);
            cs.newLineAtOffset(margin + 5, tableY);
            cs.showText("SKU");
            cs.newLineAtOffset(100, 0);
            cs.showText("Description");
            cs.newLineAtOffset(220, 0);
            cs.showText("Qty");
            cs.newLineAtOffset(40, 0);
            cs.showText("Price");
            cs.newLineAtOffset(60, 0);
            cs.showText("Total");
            cs.endText();

            // Items
            List<InvoiceItem> items = invoice.getItems();
            float curY = tableY - 15;
            cs.setFont(PDType1Font.HELVETICA, 10);
            if (items != null) {
                for (InvoiceItem it : items) {
                    cs.beginText();
                    cs.newLineAtOffset(margin + 5, curY);
                    cs.showText(it.getSku() != null ? it.getSku() : "");
                    cs.newLineAtOffset(100, 0);
                    cs.showText(it.getDescription() != null ? truncate(it.getDescription(), 30) : "");
                    cs.newLineAtOffset(220, 0);
                    cs.showText(String.valueOf(it.getQuantity()));
                    cs.newLineAtOffset(40, 0);
                    cs.showText(it.getPrice() != null ? it.getPrice().toPlainString() : "0");
                    cs.newLineAtOffset(60, 0);
                    BigDecimal total = it.getPrice() != null ? it.getPrice().multiply(BigDecimal.valueOf(it.getQuantity())) : BigDecimal.ZERO;
                    cs.showText(total.toPlainString());
                    cs.endText();
                    curY -= 15;
                    if (curY < margin + 60) {
                        cs.close();
                        PDPage newPage = new PDPage(PDRectangle.A4);
                        doc.addPage(newPage);
                        cs = new PDPageContentStream(doc, newPage);
                        curY = newPage.getMediaBox().getHeight() - margin - 40;
                    }
                }
            }

            // Totals block
            float totalsY = curY - 20;
            cs.beginText();
            cs.newLineAtOffset(mediaBox.getWidth() - margin - 200, totalsY);
            cs.setFont(PDType1Font.HELVETICA_BOLD, 11);
            cs.showText("Subtotal: " + (invoice.getSubtotal() != null ? invoice.getSubtotal().toPlainString() : "0"));
            cs.endText();

            cs.beginText();
            cs.newLineAtOffset(mediaBox.getWidth() - margin - 200, totalsY - 15);
            cs.setFont(PDType1Font.HELVETICA_BOLD, 11);
            cs.showText("GST: " + (invoice.getGstTotal() != null ? invoice.getGstTotal().toPlainString() : "0"));
            cs.endText();

            cs.beginText();
            cs.newLineAtOffset(mediaBox.getWidth() - margin - 200, totalsY - 30);
            cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
            cs.showText("Total: " + (invoice.getTotal() != null ? invoice.getTotal().toPlainString() : "0"));
            cs.endText();

            // Footer with page numbers
            int pages = doc.getNumberOfPages();
            for (int i = 0; i < pages; i++) {
                PDPage p = doc.getPage(i);
                try (PDPageContentStream footer = new PDPageContentStream(doc, p, PDPageContentStream.AppendMode.APPEND, true, true)) {
                    footer.beginText();
                    footer.setFont(PDType1Font.HELVETICA, 9);
                    footer.newLineAtOffset(margin, 20);
                    footer.showText("Generated by Inventory System");
                    footer.endText();

                    footer.beginText();
                    footer.setFont(PDType1Font.HELVETICA, 9);
                    footer.newLineAtOffset(p.getMediaBox().getWidth() - margin - 80, 20);
                    footer.showText("Page " + (i + 1) + " of " + pages);
                    footer.endText();
                }
            }

            cs.close();

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            doc.save(bos);
            return bos.toByteArray();
        }
    }

    private String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }
}
package com.example.inventory.service;

import com.example.inventory.dto.InvoiceDetailResponse;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;

@Service
public class InvoicePdfService {

    public byte[] generatePdf(InvoiceDetailResponse detail) {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                // Optional logo: look for src/main/resources/static/logo.png on classpath
                try (java.io.InputStream logoStream = this.getClass().getResourceAsStream("/static/logo.png")) {
                    if (logoStream != null) {
                        byte[] logoBytes = logoStream.readAllBytes();
                        var pdImage = org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory.createFromImage(doc, javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(logoBytes)));
                        // draw logo at top-left
                        cs.drawImage(pdImage, 50, 760, 120, 40);
                    }
                } catch (Exception ex) {
                    // ignore logo errors and continue
                    System.out.println("Logo not found or failed to render: " + ex.getMessage());
                }
                // Header: Company
                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 18);
                cs.newLineAtOffset(50, 800);
                cs.showText("Your Company Name");
                cs.endText();

                // Invoice title & meta
                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 14);
                cs.newLineAtOffset(400, 800);
                cs.showText("Tax Invoice");
                cs.endText();

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 10);
                cs.newLineAtOffset(400, 785);
                cs.showText("Invoice: " + detail.getInvoiceNumber());
                cs.endText();

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 10);
                cs.newLineAtOffset(400, 770);
                cs.showText("Date: " + detail.getInvoiceDate().toString());
                cs.endText();

                int y = 740;
                cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
                cs.beginText(); cs.newLineAtOffset(50, y); cs.showText("Items"); cs.endText();
                y -= 18;
                cs.setFont(PDType1Font.HELVETICA_BOLD, 10);
                cs.beginText(); cs.newLineAtOffset(50, y); cs.showText("Product"); cs.newLineAtOffset(250, 0); cs.showText("Qty"); cs.newLineAtOffset(50, 0); cs.showText("Price"); cs.newLineAtOffset(60, 0); cs.showText("Total"); cs.endText();
                y -= 12;
                cs.setFont(PDType1Font.HELVETICA, 10);
                for (var it : detail.getItems()) {
                    cs.beginText(); cs.newLineAtOffset(50, y); cs.showText((it.getProductName() == null ? "" : it.getProductName())); cs.newLineAtOffset(250, 0); cs.showText(String.valueOf(it.getQty())); cs.newLineAtOffset(50, 0); cs.showText(String.format("%.2f", it.getUnitPrice())); cs.newLineAtOffset(60, 0); cs.showText(String.format("%.2f", it.getTotalAmount())); cs.endText();
                    y -= 14;
                    if (y < 100) { // new page
                        cs.close();
                        page = new PDPage(PDRectangle.A4);
                        doc.addPage(page);
                        y = 780;
                    }
                }

                // Totals and tax breakdown
                y -= 10;
                cs.beginText(); cs.newLineAtOffset(350, y); cs.showText("Subtotal: " + String.format("%.2f", detail.getSubtotal())); cs.endText();
                y -= 12;
                cs.beginText(); cs.newLineAtOffset(350, y); cs.showText("GST: " + String.format("%.2f", detail.getTotalGst())); cs.endText();
                y -= 12;
                cs.beginText(); cs.newLineAtOffset(350, y); cs.setFont(PDType1Font.HELVETICA_BOLD, 12); cs.showText("Total: " + String.format("%.2f", detail.getTotalAmount())); cs.endText();
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.save(out);
            return out.toByteArray();
        } catch (Exception ex) {
            throw new RuntimeException("Failed to generate PDF: " + ex.getMessage());
        }
    }
}
