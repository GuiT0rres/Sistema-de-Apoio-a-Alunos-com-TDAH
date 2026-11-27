package br.edu.cesmac.apoio.validacao;

import jakarta.validation.constraints.NotBlank;

public record DecisaoValidacaoRequestDTO(
        @NotBlank(message = "Informe a decisão (APROVAR, REJEITAR ou REAVALIACAO).")
        String decisao,

        @NotBlank(message = "O parecer fundamentado é obrigatório.")
        String parecerValidacao
) {
}
