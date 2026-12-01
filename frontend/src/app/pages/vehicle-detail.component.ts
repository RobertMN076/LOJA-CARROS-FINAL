import { Component, inject, OnInit, signal } from '@angular/core';
import { CurrencyPipe, DecimalPipe } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Veiculo } from '../models/vehicle.model';
import { VeiculoService } from '../core/vehicle.service';
import { mensagemErro } from '../core/api-error';

@Component({
  standalone: true,
  imports: [RouterLink, CurrencyPipe, DecimalPipe],
  template: `
    <section class="section vehicle-detail-section"><div class="container">
      <div class="breadcrumb"><a routerLink="/">Início</a><span>/</span><a routerLink="/veiculos">Veículos</a><span>/</span><strong>{{ veiculo()?.modelo || 'Detalhes' }}</strong></div>
      @if (carregando()) { <div class="loading-state"><span class="spinner"></span> Carregando detalhes...</div> }
      @else if (erro()) { <div class="alert error" role="alert">{{ erro() }} <a routerLink="/veiculos">Voltar ao catálogo</a></div> }
      @else if (veiculo(); as carro) {
        <div class="detail-top"><div><span class="eyebrow">{{ carro.marca }} • DISPONÍVEL</span><h1>{{ carro.modelo }}</h1><p>{{ carro.anoFabricacao }}/{{ carro.anoModelo }} · {{ carro.transmissao }} · {{ carro.combustivel }}</p></div><div class="detail-price-label">A PARTIR DE <strong>{{ carro.preco | currency:'BRL':'symbol':'1.2-2':'pt-BR' }}</strong></div></div>
        <div class="detail-grid"><div>
            <div class="detail-photo"><img [src]="api.fotoUrl(carro.id)" [alt]="'Fotografia de ' + carro.marca + ' ' + carro.modelo" (error)="fotoIndisponivel($event)" /><span>FOTOGRAFIA DO VEÍCULO</span></div>
            <div class="detail-card"><span class="eyebrow">CONHEÇA O VEÍCULO</span><h2>Sobre este modelo</h2><p class="description-text">{{ carro.descricao }}</p></div>
          </div><aside class="detail-sidebar"><div class="detail-card"><span class="eyebrow">FICHA TÉCNICA</span><h2>Os detalhes importam.</h2><dl class="spec-list"><div><dt>Marca</dt><dd>{{ carro.marca }}</dd></div><div><dt>Modelo</dt><dd>{{ carro.modelo }}</dd></div><div><dt>Ano de fabricação</dt><dd>{{ carro.anoFabricacao }}</dd></div><div><dt>Ano do modelo</dt><dd>{{ carro.anoModelo }}</dd></div><div><dt>Quilometragem</dt><dd>{{ carro.quilometragem | number:'1.0-0':'pt-BR' }} km</dd></div><div><dt>Combustível</dt><dd>{{ carro.combustivel }}</dd></div><div><dt>Transmissão</dt><dd>{{ carro.transmissao }}</dd></div><div><dt>Cor</dt><dd>{{ carro.cor }}</dd></div><div><dt>Situação</dt><dd><span class="status-dot"></span> Disponível</dd></div></dl></div>
            <div class="schedule-soon"><span class="eyebrow">VIVA A EXPERIÊNCIA</span><h3>Test drive</h3><p>Reserve 30 minutos para conhecer o veículo.</p><a data-testid="schedule-link" class="btn btn-dark" [routerLink]="['/veiculos', carro.id, 'agendar']">Agendar test drive ↗</a></div>
          </aside></div>
      }
    </div></section>
  `
})
export class VehicleDetailComponent implements OnInit {
  readonly api = inject(VeiculoService);
  private readonly rota = inject(ActivatedRoute);
  readonly veiculo = signal<Veiculo | null>(null);
  readonly carregando = signal(true);
  readonly erro = signal('');
  ngOnInit(): void {
    const id = Number(this.rota.snapshot.paramMap.get('id'));
    if (!Number.isSafeInteger(id) || id <= 0) { this.erro.set('Identificador do veículo inválido.'); this.carregando.set(false); return; }
    this.api.buscar(id).subscribe({
      next: carro => { this.veiculo.set(carro); this.carregando.set(false); },
      error: falha => { this.erro.set(mensagemErro(falha)); this.carregando.set(false); }
    });
  }
  fotoIndisponivel(evento: Event): void { const img = evento.target as HTMLImageElement; if (!img.src.endsWith('/images/vehicle-placeholder.svg')) img.src = '/images/vehicle-placeholder.svg'; }
}
