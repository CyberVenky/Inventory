import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { map } from 'rxjs/operators';
import { Observable } from 'rxjs';

const API = '';

@Injectable({ providedIn: 'root' })
export class ProductService {
  constructor(private http: HttpClient) {}
  list(q?: string) { const params: any = {}; if (q) params.q = q; return this.http.get(API + '/api/products', { params }); }
  get(id: number) { return this.http.get(API + '/api/products/' + id); }
  create(data: any) { return this.http.post(API + '/api/products', data); }
  importExcel(file: File) {
    const form = new FormData();
    form.append('file', file, file.name);
    return this.http.post('/api/products/import', form, {
      reportProgress: true,
      observe: 'events'
    }).pipe(map((event: any) => {
      // Convert HttpEvents into simplified events for component
      if (event.type === 1 && event['loaded'] && event['total']) {
        return { type: 'progress', percentage: Math.round(100 * event.loaded / event.total) };
      } else if (event.type === 4) {
        return { type: 'complete', body: event.body };
      }
      return { type: 'other' };
    }));
  }
  update(id: number, data: any) { return this.http.put(API + '/api/products/' + id, data); }
  delete(id: number) { return this.http.delete(API + '/api/products/' + id); }
}
