import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { isAdmin } from '../core/auth';
import { errorMessage } from '../core/errors';
import { Customer } from '../core/models';

@Component({
  selector: 'app-customers',
  imports: [FormsModule],
  template: `
    <h2>Clients</h2>

    @if (admin) {
      <form class="card form" (ngSubmit)="save()">
        <h3>{{ editingId() ? 'Modifier le client' : 'Nouveau client' }}</h3>
        <input name="name" [(ngModel)]="form.name" placeholder="Nom" required />
        <input name="address" [(ngModel)]="form.address" placeholder="Adresse" />
        <input name="email" [(ngModel)]="form.email" placeholder="Email" type="email" required />
        <input name="phone" [(ngModel)]="form.phone" placeholder="Téléphone" />
        <div class="actions">
          <button type="submit">{{ editingId() ? 'Enregistrer' : 'Créer' }}</button>
          @if (editingId()) { <button type="button" class="secondary" (click)="reset()">Annuler</button> }
        </div>
      </form>
    }

    @if (error()) { <p class="error">{{ error() }}</p> }

    <div class="toolbar">
      <input [(ngModel)]="keyword" placeholder="Rechercher par nom…" (keyup.enter)="load()" />
      <button class="secondary" (click)="load()">Rechercher</button>
    </div>

    <table>
      <thead><tr><th>Nom</th><th>Adresse</th><th>Email</th><th>Téléphone</th><th></th></tr></thead>
      <tbody>
        @for (c of customers(); track c.id) {
          <tr>
            <td>{{ c.name }}</td><td>{{ c.address }}</td><td>{{ c.email }}</td><td>{{ c.phone }}</td>
            <td class="row-actions">
              <button class="link" (click)="showEvents(c.id)">Événements</button>
              @if (admin) {
                <button class="link" (click)="edit(c)">Modifier</button>
                <button class="link danger" (click)="remove(c.id)">Supprimer</button>
              }
            </td>
          </tr>
        } @empty {
          <tr><td colspan="5" class="muted">Aucun client</td></tr>
        }
      </tbody>
    </table>

    @if (events().length) {
      <div class="card">
        <h3>Event Store <button class="link" (click)="events.set([])">fermer</button></h3>
        @for (e of events(); track e.sequence) {
          <div class="event"><b>#{{ e.sequence }} {{ e.type }}</b> <span class="muted">{{ e.timestamp }}</span></div>
        }
      </div>
    }
  `,
})
export class CustomersPage implements OnInit {
  private api = inject(ApiService);
  admin = isAdmin();
  customers = signal<Customer[]>([]);
  events = signal<any[]>([]);
  error = signal('');
  editingId = signal<string | null>(null);
  keyword = '';
  form = { name: '', address: '', email: '', phone: '' };

  ngOnInit() { this.load(); }

  load() {
    this.api.customers(this.keyword).subscribe({
      next: (d) => { this.customers.set(d); this.error.set(''); },
      error: (e) => this.error.set(errorMessage(e)),
    });
  }

  save() {
    const id = this.editingId();
    const req = id ? this.api.updateCustomer(id, this.form) : this.api.createCustomer(this.form);
    // petit délai : la projection (côté query) est mise à jour de façon asynchrone
    req.subscribe({ next: () => { this.reset(); setTimeout(() => this.load(), 500); }, error: (e) => this.error.set(errorMessage(e)) });
  }

  edit(c: Customer) {
    this.editingId.set(c.id);
    this.form = { name: c.name, address: c.address, email: c.email, phone: c.phone };
  }

  remove(id: string) {
    if (!confirm('Supprimer ce client ?')) return;
    this.api.deleteCustomer(id).subscribe({ next: () => setTimeout(() => this.load(), 500), error: (e) => this.error.set(errorMessage(e)) });
  }

  showEvents(id: string) {
    this.api.eventStore('customer', id).subscribe({ next: (d) => this.events.set(d), error: (e) => this.error.set(errorMessage(e)) });
  }

  reset() {
    this.editingId.set(null);
    this.form = { name: '', address: '', email: '', phone: '' };
  }
}
