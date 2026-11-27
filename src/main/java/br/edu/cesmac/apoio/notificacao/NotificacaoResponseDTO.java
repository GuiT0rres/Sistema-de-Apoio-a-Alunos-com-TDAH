package br.edu.cesmac.apoio.notificacao;

import java.time.LocalDateTime;

public record NotificacaoResponseDTO(
        Long id,
        Short categoria,
        String categoriaRotulo,
        String titulo,
        String mensagemCurta,
        boolean statusLeitura,
        LocalDateTime enviadoEm
) {
    public static NotificacaoResponseDTO fromEntity(Notificacao n) {
        String rotulo = switch (n.getCategoria()) {
            case 1 -> "Novo conteúdo";
            case 2 -> "Resposta de suporte";
            case 3 -> "Lembrete de agendamento";
            default -> "Aviso";
        };
        return new NotificacaoResponseDTO(
                n.getId(),
                n.getCategoria(),
                rotulo,
                n.getTitulo(),
                n.getMensagemCurta(),
                n.isStatusLeitura(),
                n.getEnviadoEm()
        );
    }
}
