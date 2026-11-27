package br.edu.cesmac.apoio.validacao;

import java.time.LocalDateTime;

public record FilaProfissionalItemDTO(
        Long profissionalId,
        Long usuarioId,
        String nomeCompleto,
        String registroProfissional,
        Short especialidade,
        Short statusConta,
        LocalDateTime criadoEm
) {
}
