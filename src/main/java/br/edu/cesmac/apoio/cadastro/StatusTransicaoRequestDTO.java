package br.edu.cesmac.apoio.cadastro;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record StatusTransicaoRequestDTO(
        @NotNull(message = "Informe o novo status.")
        @Min(1)
        @Max(4)
        Short status
) {
}
