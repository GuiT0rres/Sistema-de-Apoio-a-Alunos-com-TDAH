package br.edu.cesmac.apoio.suporte;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NovoChamadoRequestDTO(
        Long alunoId,

        @NotNull(message = "Especialidade alvo é obrigatória.")
        @Min(value = 1, message = "Especialidade inválida.")
        @Max(value = 3, message = "Especialidade inválida.")
        Short especialidadeAlvo,

        @NotBlank(message = "Assunto do chamado é obrigatório.")
        @Size(max = 200, message = "Assunto deve ter no máximo 200 caracteres.")
        String assunto,

        @NotBlank(message = "Mensagem inicial é obrigatória.")
        @Size(max = 4000, message = "Mensagem deve ter no máximo 4000 caracteres.")
        String mensagemInicial
) {
}
