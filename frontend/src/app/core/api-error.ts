import { HttpErrorResponse } from '@angular/common/http';

export function mensagemErro(erro: unknown): string {
  if (erro instanceof HttpErrorResponse) {
    if (erro.status === 0) return 'Não foi possível conectar ao servidor. Confira se o Spring Boot está iniciado na porta 8080.';
    if (erro.status === 401) return 'Sessão expirada ou credenciais inválidas. Faça login novamente.';
    if (erro.status === 403) return 'Você não possui permissão para realizar esta operação.';
    if (erro.status === 404) return 'Registro não encontrado.';
    if (erro.status === 409) return typeof erro.error?.detail === 'string' ? erro.error.detail : 'Este registro já existe ou está em conflito com outro cadastro.';
    if (erro.status === 413) return 'Arquivo muito grande. Limite de 5 MB.';
    if (erro.status === 400) {
      const detalhe = erro.error && typeof erro.error === 'object' && 'detail' in erro.error && typeof erro.error.detail === 'string' ? erro.error.detail : null;
      return detalhe || 'Dados inválidos. Revise os campos preenchidos e tente novamente.';
    }
    if (erro.status >= 500) return 'Erro interno no servidor. Tente novamente ou consulte os logs do backend.';
    return 'A operação não pôde ser concluída.';
  }
  return erro instanceof Error ? erro.message : 'Ocorreu um erro inesperado.';
}
