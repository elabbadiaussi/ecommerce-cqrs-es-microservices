import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { API_URL } from './config';
import { Category, Customer, Order, OrderLine, OrderStatus, Product, ProductStatus, WindowStats } from './models';

const CUSTOMER = `${API_URL}/customer-service`;
const INVENTORY = `${API_URL}/inventory-service`;
const ORDER = `${API_URL}/order-service`;
const ANALYTICS = `${API_URL}/analytics-service`;

@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);
  private text = { responseType: 'text' as const };

  // ----- Customers -----
  customers(keyword = '') {
    return this.http.get<Customer[]>(`${CUSTOMER}/queries/customers`, { params: { keyword } });
  }
  createCustomer(c: Omit<Customer, 'id'>) {
    return this.http.post(`${CUSTOMER}/commands/customers`, c, this.text);
  }
  updateCustomer(id: string, c: Omit<Customer, 'id'>) {
    return this.http.put(`${CUSTOMER}/commands/customers/${id}`, c, this.text);
  }
  deleteCustomer(id: string) {
    return this.http.delete(`${CUSTOMER}/commands/customers/${id}`, this.text);
  }
  eventStore(service: 'customer' | 'inventory' | 'order', id: string) {
    const base = { customer: `${CUSTOMER}/commands/customers`, inventory: `${INVENTORY}/commands`, order: `${ORDER}/commands/orders` }[service];
    return this.http.get<any[]>(`${base}/eventStore/${id}`);
  }

  // ----- Inventory -----
  categories() {
    return this.http.get<Category[]>(`${INVENTORY}/queries/categories`);
  }
  createCategory(c: Omit<Category, 'id'>) {
    return this.http.post(`${INVENTORY}/commands/categories`, c, this.text);
  }
  products(keyword = '') {
    return this.http.get<Product[]>(`${INVENTORY}/queries/products`, { params: { keyword } });
  }
  createProduct(p: { name: string; price: number; quantity: number; categoryId: string }) {
    return this.http.post(`${INVENTORY}/commands/products`, p, this.text);
  }
  updateStock(id: string, quantity: number) {
    return this.http.put(`${INVENTORY}/commands/products/${id}/stock`, null, { ...this.text, params: { quantity } });
  }
  changeProductStatus(id: string, status: ProductStatus) {
    return this.http.put(`${INVENTORY}/commands/products/${id}/status`, null, { ...this.text, params: { status } });
  }

  // ----- Orders -----
  orders(status = '') {
    return this.http.get<Order[]>(`${ORDER}/queries/orders`, { params: { status } });
  }
  createOrder(o: { customerId: string; deliveryDate: string; deliveryAddress: string; lines: OrderLine[] }) {
    return this.http.post(`${ORDER}/commands/orders`, o, this.text);
  }
  changeOrderStatus(id: string, status: OrderStatus) {
    return this.http.put(`${ORDER}/commands/orders/${id}/status`, null, { ...this.text, params: { status } });
  }

  // ----- Analytics -----
  stats() {
    return this.http.get<WindowStats[]>(`${ANALYTICS}/analytics/stats`);
  }
}
