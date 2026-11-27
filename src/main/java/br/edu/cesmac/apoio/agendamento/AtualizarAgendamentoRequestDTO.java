package br.edu.cesmac.apoio.agendamento;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.LocalDateTime;

public record AtualizarAgendamentoRequestDTO(
        @Min(value = 1, message = "Status de agendamento inválido.")
        @Max(value = 4, message = "Status de agendamento inválido.")
        Short status,

        LocalDateTime novaDataHoraSessao,

        String linkSalaVirtual
) {
}
