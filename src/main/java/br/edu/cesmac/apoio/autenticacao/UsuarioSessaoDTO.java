package br.edu.cesmac.apoio.autenticacao;

public record UsuarioSessaoDTO(
        Long id,
        String email,
        String perfil,
        Short status
) {
}
