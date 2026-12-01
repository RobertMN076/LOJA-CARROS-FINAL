import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { AuthService } from '../core/auth.service';
import { FeedbackService } from '../core/feedback.service';
import { mensagemErro } from '../core/api-error';

@Component({
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <section class="auth-section"><div class="container auth-grid"><div class="auth-story"><span class="eyebrow light">FAÇA PARTE DA VÉRTICE</span><h1>Seu próximo<br/><em>capítulo</em><br/>começa aqui.</h1><p>Crie sua conta para ter acesso aos recursos da nossa concessionária.</p><div class="auth-art">V<span>.</span></div></div>
      <div class="auth-form-card"><span class="eyebrow">COMECE AGORA</span><h2>Crie sua conta</h2><p>Leva só alguns instantes.</p>
        <form [formGroup]="form" (ngSubmit)="cadastrar()" novalidate>
          <label class="field"><span>Nome completo</span><input formControlName="nome" type="text" maxlength="120" autocomplete="name" placeholder="Seu nome" />@if (invalido('nome')) { <small class="field-error">Informe seu nome (até 120 caracteres).</small> }</label>
          <label class="field"><span>E-mail</span><input formControlName="email" type="email" autocomplete="email" maxlength="180" placeholder="voce@exemplo.com" />@if (invalido('email')) { <small class="field-error">Informe um e-mail válido.</small> }</label>
          <label class="field"><span>Senha</span><input formControlName="senha" type="password" autocomplete="new-password" minlength="8" maxlength="72" placeholder="No mínimo 8 caracteres" />@if (invalido('senha')) { <small class="field-error">A senha deve ter de 8 a 72 caracteres.</small> }</label>
          <label class="field"><span>Confirmar senha</span><input formControlName="confirmacao" type="password" autocomplete="new-password" placeholder="Repita sua senha" />@if (form.controls.confirmacao.touched && form.controls.confirmacao.value !== form.controls.senha.value) { <small class="field-error">As senhas não coincidem.</small> }</label>
          @if (erro()) { <div class="alert error" role="alert">{{ erro() }}</div> }
          <button class="btn btn-accent btn-block btn-lg" type="submit" [disabled]="enviando()">{{ enviando() ? 'Criando conta...' : 'Criar minha conta' }} <span>↗</span></button>
        </form><p class="auth-alt">Já tem uma conta? <a routerLink="/login">Faça login</a></p>
      </div>
    </div></section>
  `
})
export class RegisterComponent {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly feedback = inject(FeedbackService);
  readonly enviando = signal(false); readonly erro = signal('');
  readonly form = this.fb.group({
    nome: ['', [Validators.required, Validators.maxLength(120)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(180)]],
    senha: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
    confirmacao: ['', Validators.required]
  });
  invalido(campo: 'nome' | 'email' | 'senha'): boolean { const c = this.form.controls[campo]; return c.invalid && (c.touched || c.dirty); }
  cadastrar(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid || this.enviando()) return;
    const { nome, email, senha, confirmacao } = this.form.getRawValue();
    if (senha !== confirmacao) { this.erro.set('As senhas informadas não coincidem.'); return; }
    if (!nome.trim()) { this.erro.set('Informe um nome válido.'); return; }
    this.enviando.set(true); this.erro.set('');
    this.auth.cadastrar({ nome: nome.trim(), email: email.trim(), senha }).pipe(finalize(() => this.enviando.set(false))).subscribe({
      next: () => { this.feedback.mostrar('Conta criada! Faça login para continuar.'); void this.router.navigate(['/login']); },
      error: falha => this.erro.set(mensagemErro(falha))
    });
  }
}
