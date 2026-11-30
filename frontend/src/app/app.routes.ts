import { Routes } from '@angular/router';
import { CustomersPage } from './pages/customers';
import { ProductsPage } from './pages/products';
import { OrdersPage } from './pages/orders';
import { AnalyticsPage } from './pages/analytics';

export const routes: Routes = [
  { path: '', redirectTo: 'customers', pathMatch: 'full' },
  { path: 'customers', component: CustomersPage },
  { path: 'products', component: ProductsPage },
  { path: 'orders', component: OrdersPage },
  { path: 'analytics', component: AnalyticsPage },
  { path: '**', redirectTo: 'customers' },
];
