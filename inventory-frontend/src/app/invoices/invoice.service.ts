import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

const API_BASE = '';

@Injectable({ providedIn: 'root' })
export class InvoiceService {
  constructor(private http: HttpClient) {}

  list(start?: string, end?: string): Observable<any> {
    const params: any = {};
    if (start) params.start = start;
    if (end) params.end = end;
    return this.http.get(API_BASE + '/api/invoices', { params });
  }

  get(id: number) {
    return this.http.get(API_BASE + `/api/invoices/${id}`);
  }

  downloadPdf(id: number) {
    return this.http.get(API_BASE + `/api/invoices/${id}/pdf`, { responseType: 'blob' });
  }

  exportCsv(start?: string, end?: string) {
    const params: any = {};
    if (start) params.start = start;
    if (end) params.end = end;
    return this.http.get(API_BASE + '/api/invoices/export', { params, responseType: 'blob' });
  }
}
