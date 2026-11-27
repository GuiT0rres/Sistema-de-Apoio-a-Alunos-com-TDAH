package br.edu.cesmac.apoio.agendamento;

import br.edu.cesmac.apoio.cadastro.Profissional;

public record ProfissionalDisponivelDTO(
        Long id,
        String nomeCompleto,
        Short especialidade,
        String especialidadeRotulo,
        String registroProfissional
) {
    public static ProfissionalDisponivelDTO fromEntity(Profissional p) {
        String rotulo = switch (p.getEspecialidade()) {
            case 1 -> "Psicologia";
            case 2 -> "Pediatria";
            case 3 -> "Outros Especialistas";
            default -> "Equipe";
        };
        return new ProfissionalDisponivelDTO(
                p.getId(),
                p.getNomeCompleto(),
                p.getEspecialidade(),
                rotulo,
                p.getRegistroProfissional()
        );
    }
}
