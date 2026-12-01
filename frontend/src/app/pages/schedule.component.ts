import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { TestDriveService } from '../core/test-drive.service';
import { VeiculoService } from '../core/vehicle.service';
import { mensagemErro } from '../core/api-error';
import { agoraLoja, TestDrive } from '../models/test-drive.model';
import { Veiculo } from '../models/vehicle.model';
import { HttpErrorResponse } from '@angular/common/http';
@Component({standalone:true, imports:[FormsModule, RouterLink], template:`
  <section class="page-banner"><div class="container"><span class="eyebrow light">EXPERIMENTE NA PRÁTICA</span><h1>Agende seu test drive.</h1><p>Escolha um horário e descubra seu próximo carro.</p></div></section>
  <section class="section"><div class="container schedule-layout">
    @if (carro(); as v) { <div class="detail-card"><span class="eyebrow">VEÍCULO ESCOLHIDO</span><h2>{{v.marca}} {{v.modelo}}</h2><img class="schedule-image" [src]="veiculos.fotoUrl(v.id)" alt="Fotografia do veículo"><p>Test drive de 30 minutos • Segunda a sábado, 08h às 18h (horário de Brasília).</p><a [routerLink]="['/veiculos',v.id]">Voltar aos detalhes</a></div> }
    <div class="detail-card"><h2>Data e horário</h2>
      @if (erro()) { <div class="alert error" role="alert">{{erro()}}</div> }
      @if (carregandoCarro()) { <div class="loading-state">Carregando veículo...</div> }
      @if (confirmado(); as t) { <div class="alert success" data-testid="booking-success" role="status">Agendamento confirmado! {{t.dataHora.slice(0,10)}} às {{t.dataHora.slice(11,16)}}.</div><a class="btn btn-dark" routerLink="/meus-agendamentos">Meus agendamentos</a> }
      @else if (carro()) {
      <form (ngSubmit)="confirmar()" novalidate>
        <label class="field"><span>Data *</span><input data-testid="booking-date" type="date" name="data" [min]="hoje" [ngModel]="data()" (ngModelChange)="alterarData($event)" [disabled]="enviando()"></label>
        @if (carregando()) { <div class="loading-state"><span class="spinner"></span> Consultando horários...</div> }
        @else if (consultado()) { @if (horarios().length===0) { <p data-testid="no-slots">Não há horários disponíveis nesta data.</p> }
          @else { <div class="field"><span>Horários disponíveis *</span><div class="time-grid">@for (h of horarios(); track h) { <button type="button" class="btn btn-outline" [class.slot-selected]="hora()===h" [attr.aria-pressed]="hora()===h" [attr.data-testid]="'slot-'+h.slice(0,5)" [disabled]="enviando()" (click)="hora.set(h)">{{h.slice(0,5)}}</button> }</div></div> } }
        <button data-testid="booking-submit" type="submit" class="btn btn-accent btn-block" [disabled]="enviando() || carregando() || !hora()">{{enviando()?'Confirmando...':'Confirmar agendamento'}}</button>
      </form> }
    </div>
  </div></section>`})
export class ScheduleComponent implements OnInit {
  readonly veiculos=inject(VeiculoService); private readonly api=inject(TestDriveService); private readonly rota=inject(ActivatedRoute);
  readonly hoje=agoraLoja().slice(0,10); readonly carro=signal<Veiculo|null>(null); readonly data=signal(''); readonly hora=signal('');
  readonly horarios=signal<string[]>([]); readonly carregandoCarro=signal(true); readonly carregando=signal(false); readonly consultado=signal(false);
  readonly erro=signal(''); readonly enviando=signal(false); readonly confirmado=signal<TestDrive|null>(null); private consulta=0;
  ngOnInit() { const id=Number(this.rota.snapshot.paramMap.get('id')); this.veiculos.buscar(id).subscribe({next:v=>{this.carro.set(v);this.carregandoCarro.set(false);},error:e=>{this.erro.set(mensagemErro(e));this.carregandoCarro.set(false);}}); }
  alterarData(data:string, limparErro=true) {
    const versao=++this.consulta; this.data.set(data);this.hora.set('');this.horarios.set([]);this.consultado.set(false);this.carregando.set(false);
    if(limparErro)this.erro.set('');
    const carro=this.carro(); if(!carro || !data)return;
    if(data<this.hoje){this.erro.set('Escolha uma data futura ou a data de hoje.');return;}
    this.carregando.set(true);
    this.api.disponibilidade(carro.id,data).subscribe({next:hs=>{if(versao!==this.consulta)return;this.horarios.set(hs);this.consultado.set(true);this.carregando.set(false);},error:e=>{if(versao!==this.consulta)return;this.erro.set(mensagemErro(e));this.carregando.set(false);}});
  }
  confirmar(){ const carro=this.carro(); const h=this.hora(); if(!carro || !h || !this.horarios().includes(h) || this.enviando())return;
    this.enviando.set(true);this.erro.set('');
    this.api.agendar(carro.id,`${this.data()}T${h.slice(0,5)}:00`).subscribe({next:t=>{this.confirmado.set(t);this.enviando.set(false);},error:e=>{this.enviando.set(false);this.erro.set(mensagemErro(e));if(e instanceof HttpErrorResponse && (e.status===409 || e.status===400))this.alterarData(this.data(),false);}});
  }
}
