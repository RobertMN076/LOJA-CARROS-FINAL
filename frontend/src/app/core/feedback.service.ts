import { Injectable, signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class FeedbackService {
  readonly notificacao = signal<{ tipo: 'sucesso' | 'erro'; texto: string } | null>(null);
  mostrar(texto: string, tipo: 'sucesso' | 'erro' = 'sucesso'): void { this.notificacao.set({ tipo, texto }); }
  limpar(): void { this.notificacao.set(null); }
}
