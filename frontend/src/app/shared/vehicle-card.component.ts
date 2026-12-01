import { Component, inject, input } from '@angular/core';
import { CurrencyPipe, DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Veiculo } from '../models/vehicle.model';
import { VeiculoService } from '../core/vehicle.service';

@Component({
  selector: 'app-vehicle-card',
  standalone: true,
  imports: [RouterLink, CurrencyPipe, DecimalPipe],
  template: `
    <article class="vehicle-card">
      <a [routerLink]="['/veiculos', veiculo().id]" class="vehicle-image-link" [attr.aria-label]="'Ver ' + veiculo().marca + ' ' + veiculo().modelo">
        <img [src]="api.fotoUrl(veiculo().id)" [alt]="'Foto do ' + veiculo().marca + ' ' + veiculo().modelo" loading="lazy" (error)="fotoIndisponivel($event)" />
        <span class="vehicle-photo-tag">Disponível</span>
      </a>
      <div class="vehicle-card-body">
        <span class="eyebrow">{{ veiculo().marca }}</span>
        <h3>{{ veiculo().modelo }}</h3>
        <div class="vehicle-specs"><span>{{ veiculo().anoFabricacao }}/{{ veiculo().anoModelo }}</span><span>•</span><span>{{ veiculo().quilometragem | number:'1.0-0':'pt-BR' }} km</span><span>•</span><span>{{ veiculo().transmissao }}</span></div>
        <div class="vehicle-card-bottom"><strong>{{ veiculo().preco | currency:'BRL':'symbol':'1.2-2':'pt-BR' }}</strong><a [routerLink]="['/veiculos', veiculo().id]" class="round-arrow" [attr.aria-label]="'Detalhes de ' + veiculo().modelo">↗</a></div>
      </div>
    </article>
  `
})
export class VehicleCardComponent {
  readonly veiculo = input.required<Veiculo>();
  readonly api = inject(VeiculoService);
  fotoIndisponivel(evento: Event): void {
    const img = evento.target as HTMLImageElement;
    if (!img.src.endsWith('/images/vehicle-placeholder.svg')) img.src = '/images/vehicle-placeholder.svg';
  }
}
