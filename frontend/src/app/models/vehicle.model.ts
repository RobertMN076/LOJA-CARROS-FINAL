export type SituacaoVeiculo = 'DISPONIVEL' | 'VENDIDO' | 'INATIVO';
export interface Veiculo {
  id: number;
  marca: string;
  modelo: string;
  anoFabricacao: number;
  anoModelo: number;
  cor: string;
  quilometragem: number;
  combustivel: string;
  transmissao: string;
  preco: number;
  descricao: string;
  situacao: SituacaoVeiculo;
  fotoPrincipal: string | null;
}
export type VeiculoRequest = Omit<Veiculo, 'id' | 'fotoPrincipal'>;
export interface FiltrosVeiculo {
  marca?: string;
  modelo?: string;
  precoMin?: number;
  precoMax?: number;
  ano?: number;
}
