package _x3play.main.dto;

import java.util.List;

public record RodadaPlayoffResponse(
        Integer rodada,
        String nomeRodada,
        List<PartidaPlayoffResponse> partidas
) {
}
