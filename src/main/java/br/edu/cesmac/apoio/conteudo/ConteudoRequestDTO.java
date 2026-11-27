package br.edu.cesmac.apoio.conteudo;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ConteudoRequestDTO(
        @NotBlank(message = "Título do material é obrigatório.")
        @Size(max = 200, message = "Título deve ter no máximo 200 caracteres.")
        String titulo,

        @NotNull(message = "Tipo de mídia é obrigatório.")
        @Min(value = 1, message = "Tipo de mídia inválido.")
        @Max(value = 3, message = "Tipo de mídia inválido.")
        Short tipoMidia,

        @NotNull(message = "Foco pedagógico é obrigatório.")
        @Min(value = 1, message = "Foco pedagógico inválido.")
        @Max(value = 3, message = "Foco pedagógico inválido.")
        Short focoConteudo,

        @NotBlank(message = "Recurso de reprodução é obrigatório.")
        @Size(max = 255, message = "Recurso de reprodução deve ter no máximo 255 caracteres.")
        String recursoReproducao,

        @Size(max = 100, message = "Componente assistivo deve ter no máximo 100 caracteres.")
        String componenteAssistivoVinculado,

        @Min(value = 1, message = "Status inválido.")
        @Max(value = 2, message = "Status inválido.")
        Short status
) {
}
