package br.edu.cesmac.apoio.cadastro;

public record UsuarioResumoDTO(
        Long usuarioId,
        String codigo,
        String nome,
        String perfil,
        Short anoEscolar,
        Short status,
        String email,
        String registroProfissional,
        Short especialidade,
        boolean possuiAlunoAtivoVinculado
) {
}
