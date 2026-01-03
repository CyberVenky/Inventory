import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

const API = '';

@Injectable({ providedIn: 'root' })
export class InventoryService {
  constructor(private http: HttpClient) {}
  movements(productId?: number) { const params: any = {}; if (productId) params.productId = productId; return this.http.get(API + '/api/inventory/movements', { params }); }
  record(data: any) { return this.http.post(API + '/api/inventory/movement', data); }
}
