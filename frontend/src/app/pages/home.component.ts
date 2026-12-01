import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Veiculo } from '../models/vehicle.model';
import { VeiculoService } from '../core/vehicle.service';
import { VehicleCardComponent } from '../shared/vehicle-card.component';
import { mensagemErro } from '../core/api-error';

@Component({
  standalone: true,
  imports: [RouterLink, VehicleCardComponent],
  template: `
    <section class="hero">
      <div class="container hero-grid">
        <div class="hero-copy">
          <span class="hero-label"><span class="green-dot"></span> A SUA PRÓXIMA CONQUISTA ESTÁ AQUI</span>
          <h1>Dirija o que vem <em>depois.</em></h1>
          <p>Encontre o carro que combina com sua história. Uma seleção especial, informações transparentes e o prazer de fazer a escolha certa.</p>
          <div class="hero-actions"><a routerLink="/veiculos" class="btn btn-accent btn-lg">Explorar veículos <span aria-hidden="true">↗</span></a><a routerLink="/cadastro" class="text-link">Conheça a experiência <span aria-hidden="true">→</span></a></div>
          <div class="hero-metrics"><div><strong>100%</strong><span>Transparência</span></div><div><strong>+ Fácil</strong><span>Para encontrar</span></div><div><strong>Na web</strong><span>Onde você estiver</span></div></div>
        </div>
        <div class="hero-art" aria-hidden="true"><div class="hero-halo"></div><div class="hero-circle-one"></div><div class="hero-circle-two"></div><img src="/images/hero-car.svg" alt="" /><span class="hero-art-stamp">ENCONTRE O<br/>SEU CAMINHO <b>↗</b></span><span class="hero-art-number">01 / 03</span></div>
      </div>
      <div class="container hero-bottom"><span>UMA NOVA FORMA DE ESCOLHER SEU CARRO</span><span>EXPLORE NOSSA SELEÇÃO ↓</span></div>
    </section>

    <section class="section section-featured">
      <div class="container">
        <div class="section-head"><div><span class="eyebrow">SELEÇÃO VÉRTICE</span><h2>Seu próximo carro pode<br/>estar <em>aqui.</em></h2></div><a routerLink="/veiculos" class="text-link dark">Ver todos os veículos <span aria-hidden="true">↗</span></a></div>
        @if (carregando()) { <div class="loading-state"><span class="spinner"></span> Carregando nosso estoque...</div> }
        @else if (erro()) { <div class="alert error" role="alert">{{ erro() }} <button class="link-button" (click)="carregar()">Tentar novamente</button></div> }
        @else if (destaques().length === 0) { <div class="empty-state"><h3>Novidades em breve</h3><p>Estamos preparando nosso estoque. Volte para conferir os novos veículos.</p></div> }
        @else { <div class="vehicle-grid">@for (carro of destaques(); track carro.id) { <app-vehicle-card [veiculo]="carro" /> }</div> }
      </div>
    </section>

    <section class="value-band"><div class="container value-grid"><div><span class="value-number">01</span><h3>Seleção detalhada</h3><p>Características, preços e fotografias dos veículos disponíveis em um só lugar.</p></div><div><span class="value-number">02</span><h3>Escolha consciente</h3><p>Compare informações de ano, quilometragem e motorização com tranquilidade.</p></div><div><span class="value-number">03</span><h3>Simplicidade digital</h3><p>Navegue, pesquise e descubra seu próximo carro em qualquer dispositivo.</p></div></div></section>
    <section class="bottom-cta"><div class="container bottom-cta-inner"><div><span class="eyebrow">SEU PRÓXIMO PASSO</span><h2>Pronto para encontrar<br/>um novo caminho?</h2></div><a routerLink="/veiculos" class="btn btn-accent btn-lg">Conheça nosso estoque ↗</a></div></section>
  `
})
export class HomeComponent implements OnInit {
  private readonly api = inject(VeiculoService);
  readonly destaques = signal<Veiculo[]>([]);
  readonly carregando = signal(true);
  readonly erro = signal('');
  ngOnInit(): void { this.carregar(); }
  carregar(): void {
    this.carregando.set(true); this.erro.set('');
    this.api.listar().subscribe({
      next: dados => { this.destaques.set(dados.slice(0, 3)); this.carregando.set(false); },
      error: falha => { this.erro.set(mensagemErro(falha)); this.carregando.set(false); }
    });
  }
}
