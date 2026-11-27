package br.edu.cesmac.apoio.validacao;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record AnaliseCadastroDTO(
        Long alunoId,
        String alunoNome,
        LocalDate dataNascimento,
        Short anoEscolar,
        Short statusConta,
        String responsavelNome,
        String responsavelEmail,
        String responsavelContato,
        String etapaDocumental,
        Short documentosEnviados,
        LocalDateTime dataSubmissao,
        Boolean aprovado,
        Boolean bloqueadoEdicao,
        String parecerValidacao,
        List<HistoricoItemDTO> historico
) {
    public record HistoricoItemDTO(
            String operacao,
            String descricao,
            LocalDateTime ocorridoEm
    ) {
    }
}
