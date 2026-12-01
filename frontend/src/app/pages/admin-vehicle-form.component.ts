import { Component, inject, OnInit, OnDestroy, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { finalize, of, switchMap } from 'rxjs';
import { VeiculoService } from '../core/vehicle.service';
import { FeedbackService } from '../core/feedback.service';
import { mensagemErro } from '../core/api-error';
import { SituacaoVeiculo, VeiculoRequest } from '../models/vehicle.model';

@Component({
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <section class="admin-header slim"><div class="container"><div class="breadcrumb admin-breadcrumb"><a routerLink="/admin">Painel</a><span>/</span><a routerLink="/admin/veiculos">Veículos</a><span>/</span><strong>{{ editando() ? 'Editar' : 'Novo veículo' }}</strong></div><div class="admin-header-row"><div><span class="eyebrow light">GERENCIAMENTO DE ESTOQUE</span><h1>{{ editando() ? 'Editar veículo.' : 'Cadastrar veículo.' }}</h1><p>{{ editando() ? 'Atualize os dados do automóvel.' : 'Adicione um novo automóvel ao catálogo.' }}</p></div></div></div></section>
    <section class="section admin-section"><div class="container form-layout">
      @if (carregando()) { <div class="loading-state"><span class="spinner"></span> Carregando dados...</div> }
      @else if (erroCarregamento()) { <div class="alert error" role="alert">{{ erroCarregamento() }} <a routerLink="/admin/veiculos">Voltar</a></div> }
      @else {
        <form [formGroup]="form" (ngSubmit)="salvar()" class="admin-form" novalidate>
          <div class="form-group-card"><div class="form-group-head"><span class="form-step">01</span><div><h2>Informações principais</h2><p>Os dados que identificam o automóvel.</p></div></div>
            <div class="form-two"><label class="field"><span>Marca *</span><input formControlName="marca" type="text" maxlength="80" placeholder="Ex.: Honda"/>@if (invalido('marca')) { <small class="field-error">Marca obrigatória (até 80 caracteres).</small> }</label><label class="field"><span>Modelo *</span><input formControlName="modelo" type="text" maxlength="120" placeholder="Ex.: Civic Touring" />@if (invalido('modelo')) { <small class="field-error">Modelo obrigatório (até 120 caracteres).</small> }</label></div>
            <div class="form-two"><label class="field"><span>Ano de fabricação *</span><input formControlName="anoFabricacao" type="number" min="1886" max="2100" />@if (invalido('anoFabricacao')) { <small class="field-error">Informe um ano entre 1886 e 2100.</small> }</label><label class="field"><span>Ano do modelo *</span><input formControlName="anoModelo" type="number" min="1886" max="2100" />@if (invalido('anoModelo')) { <small class="field-error">Informe um ano entre 1886 e 2100.</small> }</label></div>
            <div class="form-two"><label class="field"><span>Cor *</span><input formControlName="cor" type="text" maxlength="60" placeholder="Ex.: Prata"/>@if (invalido('cor')) { <small class="field-error">Cor obrigatória.</small> }</label><label class="field"><span>Quilometragem *</span><input formControlName="quilometragem" type="number" min="0" step="1" />@if (invalido('quilometragem')) { <small class="field-error">Informe uma quilometragem válida.</small> }</label></div>
          </div>
          <div class="form-group-card"><div class="form-group-head"><span class="form-step">02</span><div><h2>Características e preço</h2><p>Informações para ajudar o cliente na escolha.</p></div></div>
            <div class="form-two"><label class="field"><span>Combustível *</span><select formControlName="combustivel"><option value="">Selecione</option><option>Gasolina</option><option>Etanol</option><option>Flex</option><option>Diesel</option><option>Elétrico</option><option>Híbrido</option></select>@if (invalido('combustivel')) { <small class="field-error">Selecione o combustível.</small> }</label><label class="field"><span>Transmissão *</span><select formControlName="transmissao"><option value="">Selecione</option><option>Manual</option><option>Automático</option><option>CVT</option><option>Automatizado</option></select>@if (invalido('transmissao')) { <small class="field-error">Selecione a transmissão.</small> }</label></div>
            <div class="form-two"><label class="field"><span>Preço (R$) *</span><input formControlName="preco" type="number" min="0.01" step="0.01" placeholder="Ex.: 89900.00"/>@if (invalido('preco')) { <small class="field-error">Informe preço acima de R$ 0,00.</small> }</label><label class="field"><span>Situação *</span><select formControlName="situacao"><option value="DISPONIVEL">Disponível</option><option value="VENDIDO">Vendido</option><option value="INATIVO">Inativo</option></select></label></div>
            <label class="field"><span>Descrição *</span><textarea formControlName="descricao" rows="5" maxlength="2000" placeholder="Descreva os diferenciais do veículo..." ></textarea>@if (invalido('descricao')) { <small class="field-error">Informe uma descrição (até 2.000 caracteres).</small> }</label>
          </div>
          <div class="form-group-card"><div class="form-group-head"><span class="form-step">03</span><div><h2>Fotografia principal</h2><p>{{ editando() ? 'Troca opcional. Se não selecionar, a foto atual será mantida.' : 'Obrigatória para cadastrar o veículo.' }}</p></div></div>
            <label class="upload-zone" for="foto-veiculo"><span class="upload-icon">↑</span><strong>{{ arquivo()?.name || 'Selecione uma fotografia' }}</strong><span>JPG, JPEG, PNG ou WebP • Até 5 MB</span><input id="foto-veiculo" type="file" accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp" (change)="escolherFoto($event)" /></label>
            @if (preview()) { <div class="image-preview"><img [src]="preview()" alt="Prévia da foto selecionada"/><span>Pré-visualização</span></div> }
            @if (erroFoto()) { <p class="field-error" role="alert">{{ erroFoto() }}</p> }
          </div>
          @if (erro()) { <div class="alert error" role="alert">{{ erro() }}</div> }
          <div class="form-actions"><a class="btn btn-outline" routerLink="/admin/veiculos">Cancelar</a><button class="btn btn-accent btn-lg" type="submit" [disabled]="salvando()">{{ salvando() ? 'Salvando...' : (editando() ? 'Salvar alterações' : 'Cadastrar veículo') }} <span>↗</span></button></div>
        </form>
      }
    </div></section>
  `
})
export class AdminVehicleFormComponent implements OnInit, OnDestroy {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly api = inject(VeiculoService);
  private readonly rota = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly feedback = inject(FeedbackService);
  readonly editando = signal(false);
  readonly carregando = signal(false);
  readonly erroCarregamento = signal('');
  readonly salvando = signal(false);
  readonly erro = signal('');
  readonly erroFoto = signal('');
  readonly arquivo = signal<File | null>(null);
  readonly preview = signal<string | null>(null);
  private id: number | null = null;
  readonly form = this.fb.group({
    marca: ['', [Validators.required, Validators.maxLength(80)]],
    modelo: ['', [Validators.required, Validators.maxLength(120)]],
    anoFabricacao: [new Date().getFullYear(), [Validators.required, Validators.min(1886), Validators.max(2100)]],
    anoModelo: [new Date().getFullYear(), [Validators.required, Validators.min(1886), Validators.max(2100)]],
    cor: ['', [Validators.required, Validators.maxLength(60)]],
    quilometragem: [0, [Validators.required, Validators.min(0), Validators.pattern(/^\d+$/)]],
    combustivel: ['', Validators.required],
    transmissao: ['', Validators.required],
    preco: [0, [Validators.required, Validators.min(0.01), Validators.max(9999999999.99)]],
    descricao: ['', [Validators.required, Validators.maxLength(2000)]],
    situacao: ['DISPONIVEL' as SituacaoVeiculo, Validators.required]
  });
  ngOnInit(): void {
    const valorId = this.rota.snapshot.paramMap.get('id');
    if (valorId === null) return;
    this.editando.set(true);
    const id = Number(valorId);
    if (!Number.isSafeInteger(id) || id <= 0) { this.erroCarregamento.set('Identificador inválido.'); return; }
    this.id = id; this.carregando.set(true);
    this.api.buscarAdmin(id).subscribe({
      next: carro => {
        this.form.patchValue({
          marca: carro.marca, modelo: carro.modelo, anoFabricacao: carro.anoFabricacao, anoModelo: carro.anoModelo,
          cor: carro.cor, quilometragem: carro.quilometragem, combustivel: carro.combustivel, transmissao: carro.transmissao,
          preco: carro.preco, descricao: carro.descricao, situacao: carro.situacao
        }); this.carregando.set(false);
      },
      error: falha => { this.erroCarregamento.set(mensagemErro(falha)); this.carregando.set(false); }
    });
  }
  ngOnDestroy(): void { if (this.preview()) URL.revokeObjectURL(this.preview()!); }
  invalido(campo: keyof typeof this.form.controls): boolean { const c = this.form.controls[campo]; return c.invalid && (c.touched || c.dirty); }
  escolherFoto(evento: Event): void {
    const input = evento.target as HTMLInputElement;
    const foto = input.files?.[0] ?? null;
    this.erroFoto.set(''); this.arquivo.set(null);
    if (this.preview()) { URL.revokeObjectURL(this.preview()!); this.preview.set(null); }
    if (!foto) return;
    const permitidos = ['image/jpeg', 'image/png', 'image/webp'];
    if (!permitidos.includes(foto.type) || !/\.(jpe?g|png|webp)$/i.test(foto.name)) this.erroFoto.set('Formato inválido. Selecione JPG, JPEG, PNG ou WebP.');
    else if (foto.size === 0 || foto.size > 5 * 1024 * 1024) this.erroFoto.set('A fotografia deve ter entre 1 byte e 5 MB.');
    else { this.arquivo.set(foto); this.preview.set(URL.createObjectURL(foto)); }
    if (this.erroFoto()) input.value = '';
  }
  salvar(): void {
    this.form.markAllAsTouched(); this.erro.set('');
    if (this.form.invalid || this.salvando()) return;
    if (this.erroFoto()) return;
    const foto = this.arquivo();
    if (!this.editando() && !foto) { this.erroFoto.set('Selecione uma fotografia para cadastrar o veículo.'); return; }
    const dados: VeiculoRequest = this.form.getRawValue();
    this.salvando.set(true);
    const requisicao = this.editando() && this.id !== null
      ? this.api.atualizar(this.id, dados).pipe(switchMap(carro => foto ? this.api.trocarFoto(carro.id, foto) : of(carro)))
      : this.api.criar(dados, foto!);
    requisicao.pipe(finalize(() => this.salvando.set(false))).subscribe({
      next: () => { this.feedback.mostrar(this.editando() ? 'Veículo atualizado com sucesso.' : 'Veículo cadastrado com sucesso.'); void this.router.navigate(['/admin/veiculos']); },
      error: falha => this.erro.set(mensagemErro(falha) + (this.editando() && foto ? ' Se os dados foram salvos, confira se a foto também foi atualizada.' : ''))
    });
  }
}
