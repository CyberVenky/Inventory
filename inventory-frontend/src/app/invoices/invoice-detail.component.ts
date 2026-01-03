import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { InvoiceService } from './invoice.service';

@Component({
  selector: 'app-invoice-detail',
  template: `
    <div *ngIf="invoice">
      <h3>Invoice {{invoice.invoiceNumber}}</h3>
      <p>Date: {{invoice.invoiceDate}}</p>
      <p>Total: {{invoice.totalAmount}}</p>
      <button class="btn btn-sm btn-outline-primary" (click)="downloadPdf()">Download PDF</button>
      <hr />
      <h5>Items</h5>
      <table class="table table-sm">
        <thead><tr><th>Product</th><th>Qty</th><th>Price</th><th>Total</th></tr></thead>
        <tbody>
          <tr *ngFor="let it of invoice.items">
            <td>{{it.productName}}</td>
            <td>{{it.qty}}</td>
            <td>{{it.unitPrice}}</td>
            <td>{{it.totalAmount}}</td>
          </tr>
        </tbody>
      </table>
    </div>
  `
})
export class InvoiceDetailComponent implements OnInit {
  invoice: any;
  id: number;
  constructor(private route: ActivatedRoute, private svc: InvoiceService) {
    this.id = Number(this.route.snapshot.paramMap.get('id'));
  }
  ngOnInit() { this.load(); }
  load() { this.svc.get(this.id).subscribe(inv => { this.invoice = inv; }); }
  downloadPdf() { this.svc.downloadPdf(this.id).subscribe(blob => { const url = window.URL.createObjectURL(blob); const a = document.createElement('a'); a.href = url; a.download = 'invoice-' + this.id + '.pdf'; a.click(); window.URL.revokeObjectURL(url); }); }
}
