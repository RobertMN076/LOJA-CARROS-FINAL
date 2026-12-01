import { Component, inject, OnInit, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { VeiculoService } from '../core/vehicle.service';
import { Veiculo } from '../models/vehicle.model';
import { mensagemErro } from '../core/api-error';

@Component({
  standalone: true,
  imports: [RouterLink, CurrencyPipe],
  template: `
    <section class="admin-header"><div class="container"><div class="breadcrumb admin-breadcrumb"><a routerLink="/">Início</a><span>/</span><strong>Painel administrativo</strong></div><div class="admin-header-row"><div><span class="eyebrow light">ÁREA RESTRITA • ADMIN</span><h1>Visão geral da loja.</h1><p>Gerencie seu estoque e os test drives.</p></div><div class="schedule-actions"><a class="btn btn-accent" routerLink="/admin/veiculos/novo">+ Cadastrar veículo</a><a class="btn btn-accent" routerLink="/admin/agendamentos">Agendamentos</a></div></div></div></section>
    <section class="section admin-section"><div class="container">
      @if (carregando()) { <div class="loading-state"><span class="spinner"></span> Carregando indicadores...</div> }
      @else if (erro()) { <div class="alert error" role="alert">{{ erro() }} <button type="button" class="link-button" (click)="carregar()">Tentar novamente</button></div> }
      @else {
        <div class="stats-grid"><div class="stat-card"><span>Veículos cadastrados</span><strong>{{ veiculos().length }}</strong><small>Total no sistema</small></div><div class="stat-card"><span>Disponíveis</span><strong>{{ contar('DISPONIVEL') }}</strong><small>Visíveis no catálogo</small></div><div class="stat-card"><span>Vendidos</span><strong>{{ contar('VENDIDO') }}</strong><small>Registrados como vendidos</small></div><div class="stat-card"><span>Inativos</span><strong>{{ contar('INATIVO') }}</strong><small>Fora do catálogo</small></div></div>
        <div class="admin-panel"><div class="admin-panel-header"><div><span class="eyebrow">GERENCIAMENTO</span><h2>Últimos veículos</h2></div><a class="text-link dark" routerLink="/admin/veiculos">Gerenciar estoque ↗</a></div>
          @if (veiculos().length === 0) { <div class="empty-state"><h3>Estoque vazio</h3><p>Cadastre seu primeiro veículo para começar.</p><a class="btn btn-dark" routerLink="/admin/veiculos/novo">Cadastrar veículo</a></div> }
          @else { <div class="table-scroll"><table class="data-table"><thead><tr><th>Veículo</th><th>Ano</th><th>Preço</th><th>Situação</th><th></th></tr></thead><tbody>@for (carro of veiculos().slice(0, 6); track carro.id) { <tr><td><strong>{{ carro.marca }} {{ carro.modelo }}</strong><small>ID #{{ carro.id }}</small></td><td>{{ carro.anoFabricacao }}/{{ carro.anoModelo }}</td><td>{{ carro.preco | currency:'BRL':'symbol':'1.2-2':'pt-BR' }}</td><td><span class="status" [class.status-good]="carro.situacao === 'DISPONIVEL'" [class.status-muted]="carro.situacao === 'INATIVO'">{{ rotulo(carro.situacao) }}</span></td><td><a class="table-link" [routerLink]="['/admin/veiculos', carro.id, 'editar']">Editar ↗</a></td></tr> }</tbody></table></div> }
        </div>
      }
    </div></section>
  `
})
export class AdminDashboardComponent implements OnInit {
  private readonly api = inject(VeiculoService);
  readonly veiculos = signal<Veiculo[]>([]); readonly carregando = signal(true); readonly erro = signal('');
  ngOnInit(): void { this.carregar(); }
  carregar(): void {
    this.carregando.set(true); this.erro.set('');
    this.api.listarAdmin().subscribe({
      next: carros => { this.veiculos.set([...carros].sort((a, b) => b.id - a.id)); this.carregando.set(false); },
      error: falha => { this.erro.set(mensagemErro(falha)); this.carregando.set(false); }
    });
  }
  contar(situacao: Veiculo['situacao']): number { return this.veiculos().filter(v => v.situacao === situacao).length; }
  rotulo(situacao: Veiculo['situacao']): string { return situacao === 'DISPONIVEL' ? 'Disponível' : situacao === 'VENDIDO' ? 'Vendido' : 'Inativo'; }
}
