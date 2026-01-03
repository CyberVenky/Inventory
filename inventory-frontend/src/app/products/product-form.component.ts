import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ProductService } from './product.service';

@Component({
  selector: 'app-product-form',
  template: `
    <div class="card p-3" style="max-width:700px">
      <h4>{{id ? 'Edit' : 'New'}} Product</h4>
      <form (ngSubmit)="save()">
        <div class="mb-2"><input class="form-control" [(ngModel)]="model.name" name="name" placeholder="Name" required /></div>
        <div class="mb-2"><input class="form-control" [(ngModel)]="model.sku" name="sku" placeholder="SKU" required /></div>
        <div class="mb-2 row">
          <div class="col"><input type="number" class="form-control" [(ngModel)]="model.costPrice" name="costPrice" placeholder="Cost" required /></div>
          <div class="col"><input type="number" class="form-control" [(ngModel)]="model.sellingPrice" name="sellingPrice" placeholder="Selling" required /></div>
        </div>
        <div class="mb-2"><button class="btn btn-primary" type="submit">Save</button></div>
      </form>
    </div>
  `
})
export class ProductFormComponent implements OnInit {
  id: number | null = null;
  model: any = { name: '', sku: '', costPrice: 0, sellingPrice: 0 };
  constructor(private route: ActivatedRoute, private svc: ProductService, private router: Router) { this.id = Number(this.route.snapshot.paramMap.get('id')); }
  ngOnInit() { if (this.id) this.svc.get(this.id).subscribe((m: any) => this.model = m); }
  save() { const op = this.id ? this.svc.update(this.id, this.model) : this.svc.create(this.model); op.subscribe(() => this.router.navigate(['/products'])); }
}
