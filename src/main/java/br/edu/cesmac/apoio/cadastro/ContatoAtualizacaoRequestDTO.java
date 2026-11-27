package br.edu.cesmac.apoio.cadastro;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ContatoAtualizacaoRequestDTO(
        @NotBlank(message = "Informe o e-mail de contato.")
        @Email(message = "Informe um e-mail válido.")
        String email
) {
}
