import { Component, inject, OnInit, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { VeiculoService } from '../core/vehicle.service';
import { Veiculo } from '../models/vehicle.model';
import { FeedbackService } from '../core/feedback.service';
import { mensagemErro } from '../core/api-error';

@Component({
  standalone: true,
  imports: [RouterLink, CurrencyPipe],
  template: `
    <section class="admin-header slim"><div class="container"><div class="breadcrumb admin-breadcrumb"><a routerLink="/admin">Painel</a><span>/</span><strong>Veículos</strong></div><div class="admin-header-row"><div><span class="eyebrow light">ESTOQUE DA LOJA</span><h1>Gerenciar veículos.</h1></div><a class="btn btn-accent" routerLink="/admin/veiculos/novo">+ Novo veículo</a></div></div></section>
    <section class="section admin-section"><div class="container"><div class="admin-panel"><div class="admin-panel-header"><div><span class="eyebrow">CONTROLE DE ESTOQUE</span><h2>Todos os veículos</h2></div><span class="results-count">{{ veiculos().length }} cadastro(s)</span></div>
      @if (carregando()) { <div class="loading-state"><span class="spinner"></span> Carregando estoque...</div> }
      @else if (erro()) { <div class="alert error" role="alert">{{ erro() }} <button type="button" class="link-button" (click)="carregar()">Tentar novamente</button></div> }
      @else if (!veiculos().length) { <div class="empty-state"><h3>Nenhum veículo cadastrado</h3><p>Adicione um veículo para torná-lo visível no catálogo.</p><a routerLink="/admin/veiculos/novo" class="btn btn-dark">Cadastrar veículo</a></div> }
      @else { <div class="table-scroll"><table class="data-table"><thead><tr><th>Veículo</th><th>Ano</th><th>Preço</th><th>Situação</th><th>Ações</th></tr></thead><tbody>
        @for (carro of veiculos(); track carro.id) { <tr><td><strong>{{ carro.marca }} {{ carro.modelo }}</strong><small>ID #{{ carro.id }} • {{ carro.cor }}</small></td><td>{{ carro.anoFabricacao }}/{{ carro.anoModelo }}</td><td>{{ carro.preco | currency:'BRL':'symbol':'1.2-2':'pt-BR' }}</td><td><span class="status" [class.status-good]="carro.situacao === 'DISPONIVEL'" [class.status-muted]="carro.situacao === 'INATIVO'">{{ rotulo(carro.situacao) }}</span></td><td class="actions-col"><a [routerLink]="['/admin/veiculos', carro.id, 'editar']" class="table-link">Editar</a><button type="button" class="table-link danger" [disabled]="desativandoId() === carro.id || carro.situacao === 'INATIVO'" (click)="desativar(carro)">{{ desativandoId() === carro.id ? 'Desativando...' : 'Desativar' }}</button></td></tr> }
      </tbody></table></div> }
    </div><p class="admin-help">A opção <strong>Desativar</strong> realiza exclusão lógica (situação INATIVO), conforme a API. Para marcar como vendido, utilize <strong>Editar</strong>.</p></div></section>
  `
})
export class AdminVehiclesComponent implements OnInit {
  private readonly api = inject(VeiculoService);
  private readonly feedback = inject(FeedbackService);
  readonly veiculos = signal<Veiculo[]>([]); readonly carregando = signal(true); readonly erro = signal(''); readonly desativandoId = signal<number | null>(null);
  ngOnInit(): void { this.carregar(); }
  carregar(): void {
    this.carregando.set(true); this.erro.set('');
    this.api.listarAdmin().subscribe({
      next: dados => { this.veiculos.set([...dados].sort((a, b) => b.id - a.id)); this.carregando.set(false); },
      error: falha => { this.erro.set(mensagemErro(falha)); this.carregando.set(false); }
    });
  }
  rotulo(situacao: Veiculo['situacao']): string { return situacao === 'DISPONIVEL' ? 'Disponível' : situacao === 'VENDIDO' ? 'Vendido' : 'Inativo'; }
  desativar(carro: Veiculo): void {
    if (this.desativandoId() || !window.confirm(`Desativar ${carro.marca} ${carro.modelo}? Ele deixará de aparecer no catálogo público.`)) return;
    this.desativandoId.set(carro.id);
    this.api.desativar(carro.id).subscribe({
      next: () => { this.desativandoId.set(null); this.feedback.mostrar('Veículo desativado com sucesso.'); this.carregar(); },
      error: falha => { this.desativandoId.set(null); this.feedback.mostrar(mensagemErro(falha), 'erro'); }
    });
  }
}
