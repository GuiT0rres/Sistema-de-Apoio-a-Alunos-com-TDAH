package br.edu.cesmac.apoio.validacao;

import java.time.LocalDateTime;

public record FilaValidacaoItemDTO(
        Long alunoId,
        String alunoNome,
        String responsavelNome,
        Short anoEscolar,
        LocalDateTime dataSubmissao,
        Short statusConta,
        String etapaDocumental,
        Short documentosEnviados
) {
}
