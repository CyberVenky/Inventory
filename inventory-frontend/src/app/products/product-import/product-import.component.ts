import { Component, EventEmitter, Output } from '@angular/core';
import { ProductService } from '../product.service';
import { LoadingService } from '../../shared/loading.service';
import { ToastService } from '../../shared/toast.service';

@Component({
  selector: 'app-product-import',
  templateUrl: './product-import.component.html'
})
export class ProductImportComponent {
  file?: File;
  progress = 0;
  @Output() imported = new EventEmitter<void>();

  constructor(private productService: ProductService, private loading: LoadingService, private toast: ToastService) {}

  onFileChange(e: Event) {
    const input = e.target as HTMLInputElement;
    this.file = input.files && input.files.length ? input.files[0] : undefined;
  }

  upload() {
    if (!this.file) { this.toast.error('Please select a file.'); return; }
    this.loading.show();
    this.productService.importExcel(this.file).subscribe({
      next: (event: any) => {
        if (event.type === 'progress') {
          this.progress = event.percentage;
        } else if (event.type === 'complete') {
          const body = event.body || {};
          const errors = body.errors || [];
          const created = body.created || 0;
          const updated = body.updated || 0;
          const skipped = body.skipped || 0;
          if (errors && errors.length) {
            this.toast.error(`Imported with ${errors.length} errors`);
            console.warn('Import errors', errors);
          } else {
            this.toast.success(`Imported: ${created} created, ${updated} updated, ${skipped} skipped`);
          }
          this.imported.emit();
          this.loading.hide();
        }
      },
      error: (err) => { this.loading.hide(); this.toast.error(err?.error?.message || 'Import failed'); }
    });
  }
}
