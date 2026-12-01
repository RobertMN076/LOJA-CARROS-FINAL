export type SituacaoTestDrive = 'CONFIRMADO' | 'CANCELADO' | 'REALIZADO';
export interface TestDrive {
  id: number; carroId: number; veiculo: string; usuarioId: number; cliente: string;
  dataHora: string; fim: string; criadoEm: string | null; situacao: SituacaoTestDrive;
}
export function agoraLoja(): string {
  const partes = new Intl.DateTimeFormat('sv-SE', {timeZone: 'America/Fortaleza', year:'numeric', month:'2-digit', day:'2-digit', hour:'2-digit', minute:'2-digit', second:'2-digit', hourCycle:'h23'}).formatToParts(new Date());
  const valor = (tipo: string) => partes.find(p => p.type === tipo)?.value ?? '';
  return `${valor('year')}-${valor('month')}-${valor('day')}T${valor('hour')}:${valor('minute')}:${valor('second')}`;
}
