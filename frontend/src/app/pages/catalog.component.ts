import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { VeiculoService } from '../core/vehicle.service';
import { Veiculo } from '../models/vehicle.model';
import { VehicleCardComponent } from '../shared/vehicle-card.component';
import { mensagemErro } from '../core/api-error';

@Component({
  standalone: true,
  imports: [FormsModule, VehicleCardComponent],
  template: `
    <section class="page-banner"><div class="container"><span class="eyebrow light">NOSSO ESTOQUE</span><div class="banner-row"><h1>Carros para cada <em>destino.</em></h1><p>Explore nosso catálogo, compare as opções e encontre o modelo ideal para a sua rotina.</p></div></div></section>
    <section class="section catalog-section"><div class="container catalog-layout">
      <aside class="filters-panel"><div class="filters-heading"><h2>Filtrar busca</h2><span class="filters-icon">☷</span></div>
        <form (ngSubmit)="buscar()" #filtroForm="ngForm" class="filter-form">
          <label class="field"><span>Marca</span><input name="marca" type="text" [(ngModel)]="marca" maxlength="80" placeholder="Ex.: Toyota" /></label>
          <label class="field"><span>Modelo</span><input name="modelo" type="text" [(ngModel)]="modelo" maxlength="120" placeholder="Ex.: Corolla" /></label>
          <div class="field"><span>Faixa de preço (R$)</span><div class="filter-two"><input name="precoMin" aria-label="Preço mínimo" type="number" min="0" step="100" [(ngModel)]="precoMin" placeholder="Mínimo" /><input name="precoMax" aria-label="Preço máximo" type="number" min="0" step="100" [(ngModel)]="precoMax" placeholder="Máximo" /></div></div>
          <label class="field"><span>Ano de fabricação</span><input name="ano" type="number" min="1886" max="2100" [(ngModel)]="ano" placeholder="Ex.: 2023" /></label>
          @if (erroFiltro()) { <p class="field-error" role="alert">{{ erroFiltro() }}</p> }
          <button class="btn btn-dark" type="submit" [disabled]="carregando()">Aplicar filtros <span>↗</span></button>
          <button class="btn-reset" type="button" (click)="limpar()">Limpar filtros</button>
        </form>
      </aside>
      <div class="catalog-results"><div class="results-heading"><div><span class="eyebrow">VEÍCULOS DISPONÍVEIS</span><h2>Encontre seu próximo carro</h2></div><span class="results-count">{{ carregando() ? '...' : veiculos().length }} veículo(s)</span></div>
        @if (carregando()) { <div class="loading-state"><span class="spinner"></span> Buscando veículos...</div> }
        @else if (erro()) { <div class="alert error" role="alert">{{ erro() }} <button type="button" class="link-button" (click)="buscar()">Tentar novamente</button></div> }
        @else if (veiculos().length === 0) { <div class="empty-state"><h3>Nenhum veículo encontrado</h3><p>Tente ajustar os filtros para encontrar outras opções.</p><button class="btn btn-outline" type="button" (click)="limpar()">Limpar busca</button></div> }
        @else { <div class="vehicle-grid compact">@for (carro of veiculos(); track carro.id) { <app-vehicle-card [veiculo]="carro" /> }</div> }
      </div>
    </div></section>
  `
})
export class CatalogComponent implements OnInit {
  private readonly api = inject(VeiculoService);
  readonly veiculos = signal<Veiculo[]>([]);
  readonly carregando = signal(true);
  readonly erro = signal('');
  readonly erroFiltro = signal('');
  marca = ''; modelo = ''; precoMin: number | null = null; precoMax: number | null = null; ano: number | null = null;
  ngOnInit(): void { this.buscar(); }
  limpar(): void { this.marca = ''; this.modelo = ''; this.precoMin = null; this.precoMax = null; this.ano = null; this.buscar(); }
  buscar(): void {
    if (this.precoMin != null && this.precoMax != null && Number(this.precoMin) > Number(this.precoMax)) {
      this.erroFiltro.set('O preço mínimo não pode ser maior que o preço máximo.'); return;
    }
    this.erroFiltro.set(''); this.erro.set(''); this.carregando.set(true);
    this.api.listar({ marca: this.marca.trim() || undefined, modelo: this.modelo.trim() || undefined, precoMin: this.precoMin ?? undefined, precoMax: this.precoMax ?? undefined, ano: this.ano ?? undefined }).subscribe({
      next: dados => { this.veiculos.set(dados); this.carregando.set(false); },
      error: falha => { this.erro.set(mensagemErro(falha)); this.carregando.set(false); }
    });
  }
}
