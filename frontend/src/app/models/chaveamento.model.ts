export interface PartidaPlayoff {
  id: number | null;
  chave: 'A' | 'B' | 'FINAL' | string;
  rodada: number;
  nomeRodada: string;
  ordem: number;
  codigoJogo: string;
  equipe1Id: number | null;
  equipe1Nome: string | null;
  equipe1Seed: number | null;
  equipe2Id: number | null;
  equipe2Nome: string | null;
  equipe2Seed: number | null;
  bye: boolean;
}

export interface RodadaPlayoff {
  rodada: number;
  nomeRodada: string;
  partidas: PartidaPlayoff[];
}

export interface Chaveamento {
  gerado: boolean;
  geradoEm: string | null;
  totalEquipes: number;
  totalEquipesAtuais: number;
  desatualizado: boolean;
  chaveA: RodadaPlayoff[];
  chaveB: RodadaPlayoff[];
  grandeFinal: PartidaPlayoff | null;
}
