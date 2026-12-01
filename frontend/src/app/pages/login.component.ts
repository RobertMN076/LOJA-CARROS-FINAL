import { Component, inject, signal } from '@angular/core';
import { ReactiveFormsModule, NonNullableFormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { AuthService } from '../core/auth.service';
import { FeedbackService } from '../core/feedback.service';
import { mensagemErro } from '../core/api-error';

@Component({
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <section class="auth-section"><div class="container auth-grid"><div class="auth-story"><span class="eyebrow light">BEM-VINDO DE VOLTA</span><h1>Uma escolha<br/><em>extraordinária</em><br/>começa aqui.</h1><p>Acesse sua conta e continue sua jornada rumo ao próximo carro.</p><div class="auth-art">V<span>.</span></div></div>
      <div class="auth-form-card"><span class="eyebrow">ACESSO À CONTA</span><h2>Entre na Vértice</h2><p>Informe suas credenciais para continuar.</p>
        <form [formGroup]="form" (ngSubmit)="entrar()" novalidate>
          <label class="field"><span>E-mail</span><input formControlName="email" type="email" autocomplete="email" placeholder="voce@exemplo.com" />@if (invalido('email')) { <small class="field-error">Informe um e-mail válido.</small> }</label>
          <label class="field"><span>Senha</span><input formControlName="senha" type="password" autocomplete="current-password" placeholder="Sua senha" />@if (invalido('senha')) { <small class="field-error">A senha é obrigatória.</small> }</label>
          @if (erro()) { <div class="alert error" role="alert">{{ erro() }}</div> }
          <button class="btn btn-accent btn-block btn-lg" type="submit" [disabled]="enviando()">{{ enviando() ? 'Entrando...' : 'Entrar na conta' }} <span>↗</span></button>
        </form><p class="auth-alt">Ainda não tem uma conta? <a routerLink="/cadastro">Cadastre-se gratuitamente</a></p>
      </div>
    </div></section>
  `
})
export class LoginComponent {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly rota = inject(ActivatedRoute);
  private readonly feedback = inject(FeedbackService);
  readonly enviando = signal(false);
  readonly erro = signal('');
  readonly form = this.fb.group({ email: ['', [Validators.required, Validators.email]], senha: ['', Validators.required] });
  invalido(campo: 'email' | 'senha'): boolean { const controle = this.form.controls[campo]; return controle.invalid && (controle.touched || controle.dirty); }
  entrar(): void {
    this.form.markAllAsTouched(); if (this.form.invalid || this.enviando()) return;
    this.enviando.set(true); this.erro.set('');
    this.auth.entrar(this.form.getRawValue()).pipe(finalize(() => this.enviando.set(false))).subscribe({
      next: () => {
        this.feedback.mostrar('Login realizado com sucesso.');
        const retorno = this.rota.snapshot.queryParamMap.get('retorno');
        const destino = retorno?.startsWith('/') && !retorno.startsWith('//') && !retorno.includes('\\') ? retorno : (this.auth.admin() ? '/admin' : '/veiculos');
        void this.router.navigateByUrl(destino);
      },
      error: falha => this.erro.set(mensagemErro(falha))
    });
  }
}
