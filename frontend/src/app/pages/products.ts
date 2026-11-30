import { Component, OnInit, inject, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { isAdmin } from '../core/auth';
import { errorMessage } from '../core/errors';
import { Category, Product, ProductStatus } from '../core/models';

@Component({
  selector: 'app-products',
  imports: [FormsModule, DecimalPipe],
  template: `
    <h2>Inventaire</h2>

    @if (admin) {
      <div class="grid2">
        <form class="card form" (ngSubmit)="saveCategory()">
          <h3>Nouvelle catégorie</h3>
          <input name="cname" [(ngModel)]="cat.name" placeholder="Nom" required />
          <input name="cdesc" [(ngModel)]="cat.description" placeholder="Description" />
          <div class="actions"><button type="submit">Créer</button></div>
        </form>

        <form class="card form" (ngSubmit)="saveProduct()">
          <h3>Nouveau produit</h3>
          <input name="pname" [(ngModel)]="prod.name" placeholder="Nom" required />
          <input name="pprice" [(ngModel)]="prod.price" type="number" placeholder="Prix" />
          <input name="pqty" [(ngModel)]="prod.quantity" type="number" placeholder="Quantité" />
          <select name="pcat" [(ngModel)]="prod.categoryId">
            <option value="">-- Catégorie --</option>
            @for (c of categories(); track c.id) { <option [value]="c.id">{{ c.name }}</option> }
          </select>
          <div class="actions"><button type="submit">Créer</button></div>
        </form>
      </div>
    }

    @if (error()) { <p class="error">{{ error() }}</p> }

    <div class="toolbar">
      <input [(ngModel)]="keyword" placeholder="Rechercher un produit…" (keyup.enter)="load()" />
      <button class="secondary" (click)="load()">Rechercher</button>
    </div>

    <table>
      <thead><tr><th>Produit</th><th>Catégorie</th><th>Prix</th><th>Stock</th><th>État</th>@if (admin) {<th>Actions</th>}</tr></thead>
      <tbody>
        @for (p of products(); track p.id) {
          <tr>
            <td>{{ p.name }}</td>
            <td>{{ p.category?.name ?? '-' }}</td>
            <td>{{ p.price | number: '1.2-2' }} DH</td>
            <td>{{ p.quantity }}</td>
            <td><span class="badge" [class]="'badge ' + p.status">{{ p.status }}</span></td>
            @if (admin) {
              <td class="row-actions">
                <input #q type="number" class="small" [value]="p.quantity" />
                <button class="link" (click)="stock(p.id, +q.value)">Stock</button>
                <select #s class="small" (change)="status(p.id, $any(s.value)); s.value = ''">
                  <option value="">Statut…</option>
                  @for (st of statuses; track st) { <option [value]="st">{{ st }}</option> }
                </select>
              </td>
            }
          </tr>
        } @empty {
          <tr><td colspan="6" class="muted">Aucun produit</td></tr>
        }
      </tbody>
    </table>
  `,
})
export class ProductsPage implements OnInit {
  private api = inject(ApiService);
  admin = isAdmin();
  products = signal<Product[]>([]);
  categories = signal<Category[]>([]);
  error = signal('');
  keyword = '';
  statuses: ProductStatus[] = ['DISPONIBLE', 'RUPTURE', 'PRODUCTION', 'ABANDON'];
  cat = { name: '', description: '' };
  prod = { name: '', price: 0, quantity: 0, categoryId: '' };

  ngOnInit() {
    this.load();
    this.loadCategories();
  }

  load() {
    this.api.products(this.keyword).subscribe({ next: (d) => { this.products.set(d); this.error.set(''); }, error: (e) => this.error.set(errorMessage(e)) });
  }

  loadCategories() {
    this.api.categories().subscribe({ next: (d) => this.categories.set(d), error: (e) => this.error.set(errorMessage(e)) });
  }

  saveCategory() {
    this.api.createCategory(this.cat).subscribe({
      next: () => { this.cat = { name: '', description: '' }; setTimeout(() => this.loadCategories(), 500); },
      error: (e) => this.error.set(errorMessage(e)),
    });
  }

  saveProduct() {
    this.api.createProduct(this.prod).subscribe({
      next: () => { this.prod = { name: '', price: 0, quantity: 0, categoryId: '' }; setTimeout(() => this.load(), 500); },
      error: (e) => this.error.set(errorMessage(e)),
    });
  }

  stock(id: string, quantity: number) {
    this.api.updateStock(id, quantity).subscribe({ next: () => setTimeout(() => this.load(), 500), error: (e) => this.error.set(errorMessage(e)) });
  }

  status(id: string, status: ProductStatus) {
    if (!status) return;
    this.api.changeProductStatus(id, status).subscribe({ next: () => setTimeout(() => this.load(), 500), error: (e) => this.error.set(errorMessage(e)) });
  }
}
