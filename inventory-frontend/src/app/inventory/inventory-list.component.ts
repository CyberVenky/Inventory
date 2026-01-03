import { Component, OnInit } from '@angular/core';
import { InventoryService } from './inventory.service';

@Component({
  selector: 'app-inventory-list',
  template: `
    <div>
      <h4>Inventory Movements</h4>
      <table class="table table-sm">
        <thead><tr><th>#</th><th>Product</th><th>Type</th><th>Qty</th><th>User</th><th>Date</th></tr></thead>
        <tbody>
          <tr *ngFor="let m of movements; let i=index">
            <td>{{i+1}}</td>
            <td>{{m.productId}}</td>
            <td>{{m.movementType}}</td>
            <td>{{m.quantity}}</td>
            <td>{{m.performedById}}</td>
            <td>{{m.createdAt}}</td>
          </tr>
        </tbody>
      </table>
    </div>
  `
})
export class InventoryListComponent implements OnInit {
  movements: any[] = [];
  constructor(private svc: InventoryService) {}
  ngOnInit() { this.svc.movements().subscribe((p: any) => this.movements = p.content || p); }
}
