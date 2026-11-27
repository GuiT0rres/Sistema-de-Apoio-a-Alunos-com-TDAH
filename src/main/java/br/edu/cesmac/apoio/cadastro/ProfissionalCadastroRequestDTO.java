package br.edu.cesmac.apoio.cadastro;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProfissionalCadastroRequestDTO(
        @NotBlank(message = "Informe o nome completo.")
        @Size(max = 160)
        String nomeCompleto,

        @NotBlank(message = "Informe o CPF.")
        String cpf,

        @NotBlank(message = "Informe o e-mail profissional.")
        @Email(message = "Informe um e-mail profissional válido.")
        String emailProfissional,

        @NotBlank(message = "Informe o telefone com DDD.")
        @Size(max = 15)
        String contato,

        @NotNull(message = "Informe a especialidade.")
        @Min(value = 1, message = "Especialidade inválida.")
        @Max(value = 3, message = "Especialidade inválida.")
        Short especialidade,

        @NotBlank(message = "Informe o conselho/UF.")
        @Size(max = 30)
        String conselhoUf,

        @NotBlank(message = "Informe o número de registro.")
        @Size(max = 40)
        String numeroRegistro,

        @AssertTrue(message = "É obrigatório confirmar a declaração de veracidade e privacidade.")
        boolean declaracaoVeracidade
) {
}
