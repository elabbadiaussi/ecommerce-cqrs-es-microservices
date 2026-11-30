import { Component, OnDestroy, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { ApiService } from '../core/api.service';
import { errorMessage } from '../core/errors';
import { WindowStats } from '../core/models';

@Component({
  selector: 'app-analytics',
  imports: [DatePipe, DecimalPipe],
  template: `
    <h2>Analytics temps réel <span class="muted">(Kafka Streams — fenêtres de 5 s)</span></h2>
    @if (error()) { <p class="error">{{ error() }}</p> }

    <div class="grid2">
      <div class="card kpi"><span class="muted">Commandes (dernière fenêtre)</span><b>{{ last()?.count ?? 0 }}</b></div>
      <div class="card kpi"><span class="muted">Montant (dernière fenêtre)</span><b>{{ (last()?.total ?? 0) | number: '1.2-2' }} DH</b></div>
    </div>

    <div class="card">
      <h3>Nombre de commandes par fenêtre</h3>
      <svg [attr.viewBox]="'0 0 ' + W + ' ' + H" class="chart">
        @for (s of stats(); track s.windowStart; let i = $index) {
          <rect [attr.x]="i * barW() + 2" [attr.y]="H - barH(s.count)" [attr.width]="barW() - 4" [attr.height]="barH(s.count)">
            <title>{{ s.windowStart | date: 'HH:mm:ss' }} : {{ s.count }} commandes, {{ s.total }} DH</title>
          </rect>
        }
      </svg>
    </div>

    <table>
      <thead><tr><th>Fenêtre</th><th>Nombre</th><th>Total</th></tr></thead>
      <tbody>
        @for (s of reversed(); track s.windowStart) {
          <tr>
            <td>{{ s.windowStart | date: 'HH:mm:ss' }} → {{ s.windowEnd | date: 'HH:mm:ss' }}</td>
            <td>{{ s.count }}</td>
            <td>{{ s.total | number: '1.2-2' }} DH</td>
          </tr>
        } @empty {
          <tr><td colspan="3" class="muted">Aucune donnée : créez des commandes</td></tr>
        }
      </tbody>
    </table>
  `,
})
export class AnalyticsPage implements OnInit, OnDestroy {
  private api = inject(ApiService);
  readonly W = 600;
  readonly H = 160;
  stats = signal<WindowStats[]>([]);
  error = signal('');
  last = computed(() => this.stats().at(-1));
  reversed = computed(() => [...this.stats()].reverse());
  private max = computed(() => Math.max(1, ...this.stats().map((s) => s.count)));
  barW = computed(() => this.W / Math.max(10, this.stats().length));
  private timer?: ReturnType<typeof setInterval>;

  ngOnInit() {
    this.refresh();
    this.timer = setInterval(() => this.refresh(), 2000);
  }

  ngOnDestroy() { clearInterval(this.timer); }

  barH(count: number) { return (count / this.max()) * (this.H - 10); }

  private refresh() {
    this.api.stats().subscribe({ next: (d) => { this.stats.set(d); this.error.set(''); }, error: (e) => this.error.set(errorMessage(e)) });
  }
}
