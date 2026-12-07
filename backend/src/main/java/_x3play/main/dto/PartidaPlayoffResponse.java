package _x3play.main.dto;

import _x3play.main.model.ChaveamentoPartida;

public record PartidaPlayoffResponse(
        Long id,
        String chave,
        Integer rodada,
        String nomeRodada,
        Integer ordem,
        String codigoJogo,
        Long equipe1Id,
        String equipe1Nome,
        Integer equipe1Seed,
        Long equipe2Id,
        String equipe2Nome,
        Integer equipe2Seed,
        boolean bye
) {
    public static PartidaPlayoffResponse fromEntity(ChaveamentoPartida entity) {
        return new PartidaPlayoffResponse(
                entity.getId(),
                entity.getChave(),
                entity.getRodada(),
                entity.getNomeRodada(),
                entity.getOrdem(),
                entity.getCodigoJogo(),
                entity.getEquipe1Id(),
                entity.getEquipe1Nome(),
                entity.getEquipe1Seed(),
                entity.getEquipe2Id(),
                entity.getEquipe2Nome(),
                entity.getEquipe2Seed(),
                entity.isBye()
        );
    }
}
