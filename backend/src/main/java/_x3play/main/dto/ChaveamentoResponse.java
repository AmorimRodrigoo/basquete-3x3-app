package _x3play.main.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record ChaveamentoResponse(
        boolean gerado,
        OffsetDateTime geradoEm,
        int totalEquipes,
        int totalEquipesAtuais,
        boolean desatualizado,
        List<RodadaPlayoffResponse> chaveA,
        List<RodadaPlayoffResponse> chaveB,
        PartidaPlayoffResponse grandeFinal
) {
}
