import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { ToastService } from '../../shared/toast.service';

@Component({
  selector: 'app-product-import-page',
  template: `
    <div class="container mt-3">
      <h3>Import Products</h3>
      <app-product-import (imported)="onImported()"></app-product-import>
    </div>
  `
})
export class ProductImportPageComponent {
  constructor(private router: Router, private toast: ToastService) {}
  onImported() { this.toast.success('Import completed. Reloading products.'); this.router.navigate(['/products']); }
}
