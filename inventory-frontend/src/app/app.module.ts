import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule, HTTP_INTERCEPTORS } from '@angular/common/http';
import { RouterModule } from '@angular/router';
import { AppComponent } from './app.component';
import { InvoiceListComponent } from './invoices/invoice-list.component';
import { InvoiceDetailComponent } from './invoices/invoice-detail.component';
import { ProductListComponent } from './products/product-list.component';
import { ProductFormComponent } from './products/product-form.component';
import { ProductImportComponent } from './products/product-import/product-import.component';
import { ProductImportPageComponent } from './products/product-import-page.component';
import { InventoryListComponent } from './inventory/inventory-list.component';
import { FormsModule } from '@angular/forms';
import { LoginComponent } from './auth/login.component';
import { ToastComponent } from './shared/toast.component';
import { LoadingComponent } from './shared/loading.component';
import { AuthGuard } from './auth/auth.guard';
import { AuthInterceptor } from './auth/auth.interceptor';


@NgModule({
  declarations: [AppComponent, InvoiceListComponent, InvoiceDetailComponent, LoginComponent],
  imports: [BrowserModule, HttpClientModule, FormsModule, RouterModule.forRoot([
    declarations: [AppComponent, InvoiceListComponent, InvoiceDetailComponent, LoginComponent, ProductListComponent, ProductFormComponent, ProductImportComponent, ProductImportPageComponent, InventoryListComponent, ToastComponent, LoadingComponent],
      { path: 'login', component: LoginComponent },
      { path: 'invoices', component: InvoiceListComponent, canActivate: [AuthGuard] },
      { path: 'invoices/:id', component: InvoiceDetailComponent, canActivate: [AuthGuard] },
       { path: 'products/import', component: ProductImportPageComponent, canActivate: [AuthGuard] },
       { path: 'products/new', component: ProductFormComponent, canActivate: [AuthGuard] },
       { path: 'products', component: ProductListComponent, canActivate: [AuthGuard] },
      { path: 'products/:id', component: ProductFormComponent, canActivate: [AuthGuard] },
      { path: 'inventory', component: InventoryListComponent, canActivate: [AuthGuard] }
  ])],
  providers: [
    { provide: HTTP_INTERCEPTORS, useClass: AuthInterceptor, multi: true }
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }
