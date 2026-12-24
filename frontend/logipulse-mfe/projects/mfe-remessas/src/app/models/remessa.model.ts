export type StatusRemessa =
  | 'CRIADA'
  | 'COLETADA'
  | 'EM_TRANSITO'
  | 'ATRASADA'
  | 'ENTREGUE';

export interface Remessa {
  id: string;
  codigoRastreio: string;
  origem: string;
  destino: string;
  transportadora: string;
  status: StatusRemessa;
  prazoLimite: string;
  atrasada?: boolean;
  criadaEm?: string;
  atualizadaEm?: string;
}

export interface CriarRemessaRequest {
  codigoRastreio: string;
  origem: string;
  destino: string;
  transportadora: string;
  prazoLimite: string;
}