import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';
import { FeedbackService } from './core/feedback.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <div class="site-shell">
      <header class="site-header">
        <div class="container header-inner">
          <a routerLink="/" class="brand" aria-label="Vértice Motors — início"><span class="brand-symbol">V<span>.</span></span><span class="brand-text">VÉRTICE <small>MOTORS</small></span></a>
          <nav class="nav-links" aria-label="Menu principal">
            <a routerLink="/" [routerLinkActiveOptions]="{exact:true}" routerLinkActive="active">Início</a>
            <a routerLink="/veiculos" routerLinkActive="active">Veículos</a>
            @if (auth.admin()) { <a routerLink="/admin" routerLinkActive="active">Painel admin</a><a routerLink="/admin/agendamentos" routerLinkActive="active">Agendamentos</a> } @else if (auth.autenticado()) { <a routerLink="/meus-agendamentos" routerLinkActive="active">Meus agendamentos</a> }
          </nav>
          <div class="header-actions">
            @if (auth.autenticado()) {
              <button class="btn btn-ghost btn-sm" type="button" (click)="sair()">Sair</button>
            } @else {
              <a routerLink="/login" class="btn btn-ghost btn-sm">Entrar</a>
              <a routerLink="/cadastro" class="btn btn-dark btn-sm">Criar conta <span aria-hidden="true">↗</span></a>
            }
          </div>
        </div>
      </header>
      <main class="main-content"><router-outlet /></main>
      <footer class="site-footer">
        <div class="container footer-grid">
          <div><a routerLink="/" class="brand brand-footer"><span class="brand-symbol">V<span>.</span></span><span class="brand-text">VÉRTICE <small>MOTORS</small></span></a><p>O próximo capítulo da sua história começa na direção certa.</p></div>
          <div class="footer-links"><strong>Explore</strong><a routerLink="/veiculos">Nosso estoque</a><a routerLink="/cadastro">Criar conta</a></div>
        </div>
        <div class="container footer-bottom"><span>© {{ ano }} Vértice Motors • Projeto acadêmico</span><span>Feito com Angular + Spring Boot</span></div>
      </footer>
      @if (feedback.notificacao(); as aviso) {
        <div class="toast" [class.toast-error]="aviso.tipo === 'erro'" role="status" aria-live="polite">
          <span>{{ aviso.tipo === 'sucesso' ? '✓' : '!' }}</span><p>{{ aviso.texto }}</p>
          <button type="button" aria-label="Fechar mensagem" (click)="feedback.limpar()">×</button>
        </div>
      }
    </div>
  `
})
export class AppComponent {
  readonly auth = inject(AuthService);
  readonly feedback = inject(FeedbackService);
  private readonly router = inject(Router);
  readonly ano = new Date().getFullYear();
  sair(): void { this.auth.sair(); this.feedback.mostrar('Você saiu da sua conta.'); void this.router.navigateByUrl('/'); }
}
