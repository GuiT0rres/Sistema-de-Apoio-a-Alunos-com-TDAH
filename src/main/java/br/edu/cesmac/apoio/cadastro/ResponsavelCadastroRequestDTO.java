package br.edu.cesmac.apoio.cadastro;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ResponsavelCadastroRequestDTO(
        @NotBlank(message = "Informe o nome completo do responsável.")
        @Size(max = 160)
        String nomeCompleto,

        @NotBlank(message = "Informe o CPF.")
        String cpf,

        @NotBlank(message = "Informe o e-mail.")
        @Email(message = "Informe um e-mail válido.")
        String email,

        @NotBlank(message = "Informe o telefone com DDD.")
        @Size(max = 15)
        String contato,

        @NotBlank(message = "Informe o CEP.")
        @Pattern(regexp = "^\\d{5}-?\\d{3}$", message = "CEP inválido.")
        String cep,

        @NotBlank(message = "Informe o logradouro.")
        @Size(max = 160)
        String logradouro,

        @NotBlank(message = "Informe o número do endereço.")
        @Size(max = 20)
        String numero,

        @NotBlank(message = "Informe o bairro.")
        @Size(max = 100)
        String bairro,

        @NotBlank(message = "Informe o município.")
        @Size(max = 100)
        String municipio,

        @NotBlank(message = "Informe a UF.")
        @Pattern(regexp = "^[A-Za-z]{2}$", message = "UF inválida.")
        String uf,

        @AssertTrue(message = "É obrigatório registrar o consentimento expresso LGPD e ECA.")
        boolean consentimentoLgpdEca
) {
}
