package br.edu.cesmac.apoio.agendamento;

import java.time.LocalDateTime;

public record AgendamentoResponseDTO(
        Long id,
        String codigoExibicao,
        Long alunoId,
        String alunoNome,
        Long profissionalId,
        String profissionalNome,
        String especialidadeRotulo,
        LocalDateTime dataHoraSessao,
        String linkSalaVirtual,
        Short status,
        String statusRotulo,
        boolean podeAlterarOuCancelar
) {
    public static AgendamentoResponseDTO fromEntity(AgendamentoSessao a, LocalDateTime agora) {
        String esp = switch (a.getProfissional().getEspecialidade()) {
            case 1 -> "Psicologia";
            case 2 -> "Pediatria";
            case 3 -> "Outros Especialistas";
            default -> "Equipe";
        };
        String st = switch (a.getStatus()) {
            case 1 -> "Solicitado";
            case 2 -> "Confirmado";
            case 3 -> "Realizado";
            case 4 -> "Cancelado";
            default -> "Solicitado";
        };
        boolean podeAlterar = (a.getStatus() == 1 || a.getStatus() == 2)
                && !a.getDataHoraSessao().isBefore(agora.plusHours(24));

        return new AgendamentoResponseDTO(
                a.getId(),
                String.format("AG-%03d", a.getId()),
                a.getAluno().getId(),
                a.getAluno().getNome(),
                a.getProfissional().getId(),
                a.getProfissional().getNomeCompleto(),
                esp,
                a.getDataHoraSessao(),
                a.getLinkSalaVirtual(),
                a.getStatus(),
                st,
                podeAlterar
        );
    }
}
