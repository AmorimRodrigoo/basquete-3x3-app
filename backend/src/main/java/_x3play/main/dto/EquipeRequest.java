package _x3play.main.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EquipeRequest(
        @NotBlank(message = "O nome do time é obrigatório.")
        @Size(max = 120, message = "O nome do time deve ter no máximo 120 caracteres.")
        String nomeTime,

        @NotBlank(message = "O nome do capitão é obrigatório.")
        @Size(max = 120, message = "O nome do capitão deve ter no máximo 120 caracteres.")
        String capitao,

        @NotBlank(message = "A cidade é obrigatória.")
        @Size(max = 120, message = "A cidade deve ter no máximo 120 caracteres.")
        String cidade
) {
}
