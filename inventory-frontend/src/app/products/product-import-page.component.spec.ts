import { ComponentFixture, TestBed } from '@angular/core/testing';
import { RouterTestingModule } from '@angular/router/testing';
import { ProductImportPageComponent } from './product-import-page.component';
import { ProductImportComponent } from './product-import/product-import.component';

describe('ProductImportPageComponent', () => {
  let comp: ProductImportPageComponent;
  let fixture: ComponentFixture<ProductImportPageComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({ declarations: [ProductImportPageComponent, ProductImportComponent], imports: [RouterTestingModule] }).compileComponents();
    fixture = TestBed.createComponent(ProductImportPageComponent);
    comp = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => { expect(comp).toBeTruthy(); });
});
