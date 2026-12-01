import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({ standalone: true, imports: [RouterLink], template: `<section class="section"><div class="container empty-state standalone"><span class="giant-number">403</span><h1>Acesso restrito</h1><p>Seu perfil não possui permissão para acessar esta página.</p><a class="btn btn-dark" routerLink="/">Voltar ao início ↗</a></div></section>` })
export class ForbiddenComponent {}

@Component({ standalone: true, imports: [RouterLink], template: `<section class="section"><div class="container empty-state standalone"><span class="giant-number">404</span><h1>Página não encontrada</h1><p>Não encontramos o caminho solicitado. Vamos voltar para o início?</p><a class="btn btn-dark" routerLink="/">Voltar ao início ↗</a></div></section>` })
export class NotFoundComponent {}
