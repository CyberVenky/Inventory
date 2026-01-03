import { Component, OnInit } from '@angular/core';
import { ProductService } from './product.service';

@Component({
  selector: 'app-product-list',
  template: `
    <div class="mb-3">
      <a class="btn btn-primary" routerLink="/products/new">Add Product</a>
    </div>
    <table class="table table-sm">
      <thead><tr><th>#</th><th>Name</th><th>SKU</th><th>Stock</th><th>Actions</th></tr></thead>
      <tbody>
        <tr *ngFor="let p of products; let i = index">
          <td>{{i+1}}</td>
          <td>{{p.name}}</td>
          <td>{{p.sku}}</td>
          <td>{{p.stockQuantity}}</td>
          <td>
            <a class="btn btn-sm btn-outline-primary" [routerLink]="['/products', p.id]">View</a>
          </td>
        </tr>
      </tbody>
    </table>
  `
})
export class ProductListComponent implements OnInit {
  products: any[] = [];
  showImport = false;
  constructor(private svc: ProductService) {}
  ngOnInit() { this.svc.list().subscribe((p: any) => this.products = p.content || p); }

  toggleImport() {
    this.showImport = !this.showImport;
  }
}
