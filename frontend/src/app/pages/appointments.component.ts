import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink, ActivatedRoute } from '@angular/router';
import { TestDriveService } from '../core/test-drive.service';
import { VeiculoService } from '../core/vehicle.service';
import { mensagemErro } from '../core/api-error';
import { agoraLoja, TestDrive } from '../models/test-drive.model';
import { Veiculo } from '../models/vehicle.model';
@Component({standalone:true,imports:[FormsModule,RouterLink],template:`
  <section class="page-banner"><div class="container"><span class="eyebrow light">{{admin?'ADMINISTRAÇÃO':'MINHA CONTA'}}</span><h1>{{admin?'Gerenciar agendamentos.':'Meus agendamentos.'}}</h1><p>Consulte a situação dos test drives.</p></div></section>
  <section class="section"><div class="container"><div class="admin-panel">
    @if (admin) { <form class="appointment-filters" (ngSubmit)="carregar()"><label class="field"><span>Data</span><input type="date" name="data" [(ngModel)]="data"></label><label class="field"><span>Veículo</span><select name="carroId" [(ngModel)]="carroId"><option value="">Todos</option>@for(v of carros();track v.id){<option [value]="v.id">{{v.marca}} {{v.modelo}} (#{{v.id}})</option>}</select></label><button type="submit" class="btn btn-dark" [disabled]="ocupado()!==null">Filtrar</button><button type="button" class="btn btn-outline" [disabled]="ocupado()!==null" (click)="limpar()">Limpar</button></form> }
    @if (erro()) { <div class="alert error" role="alert">{{erro()}}</div> }
    @if (aviso()) { <div class="alert success" role="status" data-testid="appointment-message">{{aviso()}}</div> }
    @if (carregando()) { <div class="loading-state"><span class="spinner"></span> Carregando agendamentos...</div> }
    @else if (registros().length===0) { <div class="empty-state"><h3>Nenhum agendamento encontrado</h3>@if (!admin) {<a class="btn btn-dark" routerLink="/veiculos">Explorar veículos</a>}</div> }
    @else { <div class="table-scroll"><table class="data-table"><thead><tr>@if(admin){<th>Cliente</th>}<th>Veículo</th><th>Data</th><th>Horário</th><th>Situação</th><th>Ações</th></tr></thead><tbody>
    @for(t of registros();track t.id){ <tr [attr.data-testid]="'appointment-'+t.id">@if(admin){<td>{{t.cliente}}</td>}<td>{{t.veiculo}}</td><td>{{formatarData(t.dataHora)}}</td><td>{{t.dataHora.slice(11,16)}} – {{t.fim.slice(11,16)}}</td><td><span class="status" [class.status-good]="t.situacao==='CONFIRMADO'" [class.status-muted]="t.situacao==='CANCELADO'">{{rotulo(t.situacao)}}</span></td><td>
      @if(podeCancelar(t)){<button type="button" class="btn btn-outline btn-sm" data-testid="cancel-appointment" [disabled]="ocupado()!==null" (click)="alterar(t,false)">Cancelar</button>}
      @if(admin && podeRealizar(t)){<button type="button" class="btn btn-dark btn-sm" [disabled]="ocupado()!==null" (click)="alterar(t,true)">Marcar realizado</button>}
      </td></tr> }
    </tbody></table></div> }
  </div></div></section>`})
export class AppointmentsComponent implements OnInit {
  private readonly api=inject(TestDriveService); private readonly veiculos=inject(VeiculoService); readonly admin=inject(ActivatedRoute).snapshot.data['admin']===true;
  readonly registros=signal<TestDrive[]>([]);readonly carros=signal<Veiculo[]>([]);readonly erro=signal('');readonly aviso=signal('');readonly carregando=signal(true);readonly ocupado=signal<number|null>(null);
  data='';carroId='';private consulta=0;
  ngOnInit(){this.carregar();if(this.admin)this.veiculos.listarAdmin().subscribe({next:v=>this.carros.set(v),error:e=>this.erro.set(mensagemErro(e))});}
  carregar(){const versao=++this.consulta;this.carregando.set(true);this.erro.set('');this.registros.set([]);(this.admin?this.api.listar(this.data,this.carroId):this.api.meus()).subscribe({next:v=>{if(versao!==this.consulta)return;this.registros.set(v);this.carregando.set(false);},error:e=>{if(versao!==this.consulta)return;this.erro.set(mensagemErro(e));this.carregando.set(false);}});}
  limpar(){this.data='';this.carroId='';this.carregar();}
  podeCancelar(t:TestDrive){return t.situacao==='CONFIRMADO' && t.dataHora>agoraLoja();}
  podeRealizar(t:TestDrive){return t.situacao==='CONFIRMADO' && t.fim<=agoraLoja();}
  formatarData(s:string){return s.slice(0,10).split('-').reverse().join('/');}
  rotulo(s:TestDrive['situacao']){return {CONFIRMADO:'Confirmado',CANCELADO:'Cancelado',REALIZADO:'Realizado'}[s];}
  alterar(t:TestDrive,realizar:boolean){if(this.ocupado()!==null || !window.confirm(realizar?'Marcar este test drive como realizado?':'Cancelar este agendamento?'))return;
    this.ocupado.set(t.id);this.erro.set('');this.aviso.set('');(realizar?this.api.realizar(t.id):this.api.cancelar(t.id)).subscribe({next:v=>{this.registros.update(lista=>lista.map(x=>x.id===v.id?v:x));this.ocupado.set(null);this.aviso.set(realizar?'Test drive realizado.':'Agendamento cancelado. Horário liberado.');},error:e=>{this.erro.set(mensagemErro(e));this.ocupado.set(null);}});}
}
