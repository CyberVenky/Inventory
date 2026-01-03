import { Component, OnInit } from '@angular/core';
import { InvoiceService } from './invoice.service';

@Component({
  selector: 'app-invoice-list',
  template: `
    <div class="mb-3">
      <button class="btn btn-primary me-2" (click)="exportCsv()">Export CSV</button>
    </div>
    <table class="table table-striped">
      <thead><tr><th>#</th><th>Invoice</th><th>Date</th><th>Total</th><th>Actions</th></tr></thead>
      <tbody>
        <tr *ngFor="let inv of invoices; let i = index">
          <td>{{i+1}}</td>
          <td>{{inv.invoiceNumber}}</td>
          <td>{{inv.invoiceDate}}</td>
          <td>{{inv.totalAmount}}</td>
          <td>
            <a class="btn btn-sm btn-outline-primary" [routerLink]="['/invoices', inv.id]">View</a>
          </td>
        </tr>
      </tbody>
    </table>
  `
})
export class InvoiceListComponent implements OnInit {
  invoices: any[] = [];
  constructor(private svc: InvoiceService) {}
  ngOnInit() { this.load(); }
  load() { this.svc.list().subscribe((p: any) => { this.invoices = p.content || p; }); }
  exportCsv() {
    this.svc.exportCsv().subscribe(blob => {
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url; a.download = 'invoices.csv'; a.click();
      window.URL.revokeObjectURL(url);
    });
  }
}
