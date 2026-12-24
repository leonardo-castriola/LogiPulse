export type StatusSla = 'NO_PRAZO' | 'EM_RISCO' | 'VIOLADO';

export interface AlertaSla {
  id: string;
  remessaId: string;
  codigoRastreio: string;
  statusRemessa: string;
  statusSla: StatusSla;
  mensagem: string;
  prazoLimite: string;
  avaliadoEm: string;
}