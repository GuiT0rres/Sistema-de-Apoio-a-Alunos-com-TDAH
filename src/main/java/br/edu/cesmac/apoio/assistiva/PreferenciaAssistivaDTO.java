package br.edu.cesmac.apoio.assistiva;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PreferenciaAssistivaDTO(
        Long alunoId,
        boolean altoContraste,

        @NotNull(message = "Nível de fonte e espaçamento é obrigatório.")
        @Min(value = 1, message = "Nível de fonte inválido.")
        @Max(value = 3, message = "Nível de fonte inválido.")
        Short fonteEspacamento,

        boolean leitorTextoVoz,
        boolean suporteVisualCalculadora
) {
    public static PreferenciaAssistivaDTO padrao(Long alunoId) {
        return new PreferenciaAssistivaDTO(alunoId, false, (short) 1, false, false);
    }

    public static PreferenciaAssistivaDTO fromEntity(PreferenciaAssistiva pref) {
        return new PreferenciaAssistivaDTO(
                pref.getAluno().getId(),
                pref.isAltoContraste(),
                pref.getFonteEspacamento(),
                pref.isLeitorTextoVoz(),
                pref.isSuporteVisualCalculadora()
        );
    }
}
