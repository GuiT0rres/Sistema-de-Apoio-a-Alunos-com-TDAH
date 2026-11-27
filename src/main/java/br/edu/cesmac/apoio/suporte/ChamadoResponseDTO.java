package br.edu.cesmac.apoio.suporte;

import java.time.LocalDateTime;

public record ChamadoResponseDTO(
        Long id,
        String codigoExibicao,
        Long alunoId,
        String alunoNome,
        Short especialidadeAlvo,
        String especialidadeRotulo,
        Long profissionalDesignadoId,
        String profissionalDesignadoNome,
        String assunto,
        Short status,
        String statusRotulo,
        LocalDateTime criadoEm,
        LocalDateTime atualizadoEm
) {
    public static ChamadoResponseDTO fromEntity(ChamadoSuporte c) {
        String espRotulo = switch (c.getEspecialidadeAlvo()) {
            case 1 -> "Psicologia";
            case 2 -> "Pediatria";
            case 3 -> "Outros Especialistas";
            default -> "Equipe";
        };
        String stRotulo = switch (c.getStatus()) {
            case 1 -> "Aberto";
            case 2 -> "Em Atendimento";
            case 3 -> "Concluído";
            default -> "Aberto";
        };
        return new ChamadoResponseDTO(
                c.getId(),
                String.format("AT-%03d", c.getId()),
                c.getAluno().getId(),
                c.getAluno().getNome(),
                c.getEspecialidadeAlvo(),
                espRotulo,
                c.getProfissionalDesignado() != null ? c.getProfissionalDesignado().getId() : null,
                c.getProfissionalDesignado() != null ? c.getProfissionalDesignado().getNomeCompleto() : "Aguardando designação",
                c.getAssunto(),
                c.getStatus(),
                stRotulo,
                c.getCriadoEm(),
                c.getAtualizadoEm()
        );
    }
}
