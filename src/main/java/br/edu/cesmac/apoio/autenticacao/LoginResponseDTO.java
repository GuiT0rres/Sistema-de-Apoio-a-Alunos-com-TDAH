package br.edu.cesmac.apoio.autenticacao;

public record LoginResponseDTO(
        String message,
        String perfil,
        String redirectUrl
) {
}
