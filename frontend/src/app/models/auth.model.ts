export type Perfil = 'ADMIN' | 'CLIENTE';
export interface Usuario { id: number; nome: string; email: string; perfil: Perfil; }
export interface LoginResponse { token: string; tipo: string; }
export interface LoginRequest { email: string; senha: string; }
export interface CadastroRequest { nome: string; email: string; senha: string; }
export interface Sessao { token: string; id: number; perfil: Perfil; exp: number; }
