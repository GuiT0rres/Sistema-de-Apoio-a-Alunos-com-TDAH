package br.edu.cesmac.apoio.guia;

import java.time.LocalDateTime;

public record GuiaResponseDTO(
        Long id,
        String codigoExibicao,
        String titulo,
        Short categoriaTema,
        String conteudoTextual,
        String autorNome,
        Short statusPublicacao,
        LocalDateTime atualizadoEm
) {
}
