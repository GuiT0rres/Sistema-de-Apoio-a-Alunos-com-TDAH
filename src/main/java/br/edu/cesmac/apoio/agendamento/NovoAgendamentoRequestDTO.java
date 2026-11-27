package br.edu.cesmac.apoio.agendamento;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record NovoAgendamentoRequestDTO(
        Long alunoId,

        @NotNull(message = "Selecione um profissional ativo da equipe.")
        Long profissionalId,

        @NotNull(message = "Informe a data e o horário da sessão.")
        LocalDateTime dataHoraSessao
) {
}
