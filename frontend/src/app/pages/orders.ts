import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { isAdmin } from '../core/auth';
import { errorMessage } from '../core/errors';
import { Customer, Order, OrderLine, OrderStatus, Product } from '../core/models';

const NEXT: Record<OrderStatus, OrderStatus[]> = {
  CREEE: ['ACTIVEE', 'ABANDONNEE'],
  ACTIVEE: ['EN_PREPARATION', 'ABANDONNEE'],
  EN_PREPARATION: ['EXPEDIEE', 'ABANDONNEE'],
  EXPEDIEE: ['LIVREE'],
  ABANDONNEE: [],
  LIVREE: [],
};

@Component({
  selector: 'app-orders',
  imports: [FormsModule, DecimalPipe],
  template: `
    <h2>Commandes</h2>

    @if (admin) {
      <form class="card form" (ngSubmit)="save()">
        <h3>Nouvelle commande</h3>
        <div class="grid2">
          <select name="cust" [(ngModel)]="customerId" required>
            <option value="">-- Client --</option>
            @for (c of customers(); track c.id) { <option [value]="c.id">{{ c.name }}</option> }
          </select>
          <input name="date" type="date" [(ngModel)]="deliveryDate" required />
        </div>
        <input name="addr" [(ngModel)]="deliveryAddress" placeholder="Adresse de livraison" />

        <h4>Lignes</h4>
        @for (l of lines; track $index; let i = $index) {
          <div class="line">
            <select [name]="'p' + i" [(ngModel)]="l.productId" (ngModelChange)="pickProduct(l)">
              <option value="">-- Produit --</option>
              @for (p of products(); track p.id) { <option [value]="p.id">{{ p.name }} ({{ p.price }} DH)</option> }
            </select>
            <input [name]="'q' + i" type="number" [(ngModel)]="l.quantity" placeholder="Qté" />
            <input [name]="'u' + i" type="number" [(ngModel)]="l.unitPrice" placeholder="Prix unitaire" />
            <input [name]="'d' + i" type="number" [(ngModel)]="l.discount" placeholder="Remise %" />
            <button type="button" class="link danger" (click)="lines.splice(i, 1)">✕</button>
          </div>
        }
        <div class="actions">
          <button type="button" class="secondary" (click)="addLine()">+ Ligne</button>
          <button type="submit">Créer la commande</button>
        </div>
      </form>
    }

    @if (error()) { <p class="error">{{ error() }}</p> }

    <div class="toolbar">
      <select [(ngModel)]="filter" (change)="load()">
        <option value="">Tous les statuts</option>
        @for (s of allStatuses; track s) { <option [value]="s">{{ s }}</option> }
      </select>
    </div>

    <table>
      <thead><tr><th>Date</th><th>Client</th><th>Livraison</th><th>Lignes</th><th>Total</th><th>Statut</th>@if (admin) {<th>Action</th>}</tr></thead>
      <tbody>
        @for (o of orders(); track o.id) {
          <tr>
            <td>{{ o.orderDate.substring(0, 16).replace('T', ' ') }}</td>
            <td>{{ customerName(o.customerId) }}</td>
            <td>{{ o.deliveryDate }}<br /><span class="muted">{{ o.deliveryAddress }}</span></td>
            <td>{{ o.lines.length }}</td>
            <td>{{ o.total | number: '1.2-2' }} DH</td>
            <td><span [class]="'badge ' + o.status">{{ o.status }}</span></td>
            @if (admin) {
              <td>
                @for (n of next(o.status); track n) {
                  <button class="link" (click)="move(o.id, n)">→ {{ n }}</button>
                }
              </td>
            }
          </tr>
        } @empty {
          <tr><td colspan="7" class="muted">Aucune commande</td></tr>
        }
      </tbody>
    </table>
  `,
})
export class OrdersPage implements OnInit {
  private api = inject(ApiService);
  admin = isAdmin();
  orders = signal<Order[]>([]);
  customers = signal<Customer[]>([]);
  products = signal<Product[]>([]);
  error = signal('');
  filter = '';
  allStatuses = Object.keys(NEXT) as OrderStatus[];
  private customerMap = computed(() => new Map(this.customers().map((c) => [c.id, c.name])));

  customerId = '';
  deliveryDate = '';
  deliveryAddress = '';
  lines: OrderLine[] = [];

  ngOnInit() {
    this.load();
    this.api.customers().subscribe({ next: (d) => this.customers.set(d), error: (e) => this.error.set(errorMessage(e)) });
    this.api.products().subscribe({ next: (d) => this.products.set(d), error: (e) => this.error.set(errorMessage(e)) });
    this.addLine();
  }

  load() {
    this.api.orders(this.filter).subscribe({ next: (d) => { this.orders.set(d); this.error.set(''); }, error: (e) => this.error.set(errorMessage(e)) });
  }

  customerName(id: string) { return this.customerMap().get(id) ?? id.substring(0, 8); }
  next(s: OrderStatus) { return NEXT[s]; }
  addLine() { this.lines.push({ productId: '', quantity: 1, unitPrice: 0, discount: 0 }); }

  pickProduct(l: OrderLine) {
    const p = this.products().find((x) => x.id === l.productId);
    if (p) l.unitPrice = p.price;
  }

  save() {
    const lines = this.lines.filter((l) => l.productId);
    this.api.createOrder({ customerId: this.customerId, deliveryDate: this.deliveryDate, deliveryAddress: this.deliveryAddress, lines }).subscribe({
      next: () => {
        this.lines = [];
        this.addLine();
        setTimeout(() => this.load(), 500);
      },
      error: (e) => this.error.set(errorMessage(e)),
    });
  }

  move(id: string, status: OrderStatus) {
    this.api.changeOrderStatus(id, status).subscribe({ next: () => setTimeout(() => this.load(), 500), error: (e) => this.error.set(errorMessage(e)) });
  }
}
