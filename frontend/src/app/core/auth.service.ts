import { computed, inject, Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { map, Observable } from 'rxjs';
import { CadastroRequest, LoginRequest, LoginResponse, Sessao, Usuario } from '../models/auth.model';

const CHAVE_SESSAO = 'vertice_auth';

export function lerToken(token: string): Sessao | null {
  try {
    const partes = token.split('.');
    if (partes.length !== 3) return null;
    const normalizado = partes[1].replace(/-/g, '+').replace(/_/g, '/');
    const json = JSON.parse(atob(normalizado.padEnd(Math.ceil(normalizado.length / 4) * 4, '='))) as Record<string, unknown>;
    const id = Number(json['sub']);
    const perfil = json['perfil'];
    const exp = Number(json['exp']);
    if (!Number.isSafeInteger(id) || id <= 0 || (perfil !== 'ADMIN' && perfil !== 'CLIENTE') || !Number.isFinite(exp) || exp * 1000 <= Date.now()) return null;
    return { token, id, perfil, exp };
  } catch { return null; }
}

function recuperarSessao(): Sessao | null {
  try { return lerToken(sessionStorage.getItem(CHAVE_SESSAO) || ''); }
  catch { return null; }
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly sessao = signal<Sessao | null>(recuperarSessao());
  readonly usuario = computed(() => this.sessao());
  readonly admin = computed(() => { const atual = this.sessao(); return atual?.perfil === 'ADMIN' && atual.exp * 1000 > Date.now(); });

  autenticado(): boolean {
    const atual = this.sessao();
    if (!atual) return false;
    if (atual.exp * 1000 <= Date.now()) { this.sair(); return false; }
    return true;
  }

  token(): string | null { return this.autenticado() ? this.sessao()?.token ?? null : null; }

  entrar(dados: LoginRequest): Observable<void> {
    return this.http.post<LoginResponse>('/api/auth/login', dados).pipe(
      map((resposta) => {
        const sessao = lerToken(resposta.token);
        if (!sessao) throw new Error('O servidor retornou um token inválido.');
        this.sessao.set(sessao);
        try { sessionStorage.setItem(CHAVE_SESSAO, resposta.token); } catch {}
      })
    );
  }

  cadastrar(dados: CadastroRequest): Observable<Usuario> {
    return this.http.post<Usuario>('/api/usuarios', dados);
  }

  sair(): void {
    this.sessao.set(null);
    try { sessionStorage.removeItem(CHAVE_SESSAO); } catch {}
  }
}
