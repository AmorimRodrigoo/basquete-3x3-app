package _x3play.main.dto;

import _x3play.main.model.Equipe;

public record EquipeResponse(
        Long id,
        String nomeTime,
        String capitao,
        String cidade
) {
    public static EquipeResponse fromEntity(Equipe equipe) {
        return new EquipeResponse(
                equipe.getId(),
                equipe.getNomeTime(),
                equipe.getCapitao(),
                equipe.getCidade()
        );
    }
}
