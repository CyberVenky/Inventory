import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { ProductImportComponent } from './product-import.component';
import { ProductService } from '../product.service';
import { of, Subject, throwError } from 'rxjs';
import { LoadingService } from '../../shared/loading.service';
import { ToastService } from '../../shared/toast.service';

class MockProductService {
  importExcel(file: File) { return of({ type: 'complete' }); }
}

class MockLoadingService { show = jasmine.createSpy('show'); hide = jasmine.createSpy('hide'); }
class MockToastService { success = jasmine.createSpy('success'); error = jasmine.createSpy('error'); }

describe('ProductImportComponent', () => {
  let comp: ProductImportComponent;
  let fixture: ComponentFixture<ProductImportComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ProductImportComponent],
      providers: [{ provide: ProductService, useClass: MockProductService }, { provide: LoadingService, useClass: MockLoadingService }, { provide: ToastService, useClass: MockToastService }]
    }).compileComponents();
    fixture = TestBed.createComponent(ProductImportComponent);
    comp = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => { expect(comp).toBeTruthy(); });

  it('shows error when no file selected', () => {
    comp.file = undefined;
    comp.upload();
    const toast = TestBed.inject(ToastService) as any;
    expect(toast.error).toHaveBeenCalledWith('Please select a file.');
  });

  it('handles progress and completion events', fakeAsync(() => {
    const subj = new Subject<any>();
    const svc = TestBed.inject(ProductService) as any;
    spyOn(svc, 'importExcel').and.returnValue(subj.asObservable());

    comp.file = new File(['x'], 'products.xlsx', { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' });
    comp.upload();
    subj.next({ type: 'progress', percentage: 25 });
    tick();
    expect(comp.progress).toBe(25);
    subj.next({ type: 'progress', percentage: 75 });
    tick();
    expect(comp.progress).toBe(75);
    subj.next({ type: 'complete' });
    tick();

    const toast = TestBed.inject(ToastService) as any;
    const loading = TestBed.inject(LoadingService) as any;
    expect(toast.success).toHaveBeenCalledWith('Products imported successfully');
    expect(loading.hide).toHaveBeenCalled();
  }));

  it('shows server-side errors when returned in body', fakeAsync(() => {
    const subj = new Subject<any>();
    const svc = TestBed.inject(ProductService) as any;
    spyOn(svc, 'importExcel').and.returnValue(subj.asObservable());
    comp.file = new File(['x'], 'products.xlsx', { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' });
    comp.upload();
    subj.next({ type: 'complete', body: { errors: ['Row 2: bad price'] } });
    tick();
    const toast = TestBed.inject(ToastService) as any;
    expect(toast.error).toHaveBeenCalledWith('Imported with 1 errors');
  }));

  it('handles service error gracefully', fakeAsync(() => {
    const svc = TestBed.inject(ProductService) as any;
    svc.importExcel = jasmine.createSpy().and.returnValue(throwError(() => ({ error: { message: 'Bad file' } })));
    comp.file = new File(['x'], 'bad.xlsx', { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' });
    comp.upload();
    tick();
    const toast = TestBed.inject(ToastService) as any;
    const loading = TestBed.inject(LoadingService) as any;
    expect(loading.hide).toHaveBeenCalled();
    expect(toast.error).toHaveBeenCalledWith('Bad file');
  }));
});
