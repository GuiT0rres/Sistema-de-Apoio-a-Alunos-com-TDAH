package br.edu.cesmac.apoio.cadastro;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import br.edu.cesmac.apoio.autenticacao.Usuario;
import br.edu.cesmac.apoio.autenticacao.UsuarioRepository;
import br.edu.cesmac.apoio.comum.ArmazenamentoPrivadoService;
import br.edu.cesmac.apoio.comum.AuditoriaService;
import br.edu.cesmac.apoio.comum.PerfilUsuario;
import br.edu.cesmac.apoio.comum.RegraNegocioException;
import br.edu.cesmac.apoio.comum.StatusCadastro;
import br.edu.cesmac.apoio.validacao.ValidacaoDocumentalRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

class CadastroServiceTest {

    @Test
    void deveBloquearInativacaoDeResponsavelQuandoHouverAlunoAtivo() {
        // Preparar
        UsuarioRepository usuarioRepo = mock(UsuarioRepository.class);
        ResponsavelRepository respRepo = mock(ResponsavelRepository.class);
        AlunoRepository alunoRepo = mock(AlunoRepository.class);
        ProfissionalRepository profRepo = mock(ProfissionalRepository.class);
        ValidacaoDocumentalRepository validacaoRepo = mock(ValidacaoDocumentalRepository.class);
        ArmazenamentoPrivadoService storage = mock(ArmazenamentoPrivadoService.class);
        AuditoriaService auditoria = mock(AuditoriaService.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);

        CadastroService service = new CadastroService(
                usuarioRepo, respRepo, alunoRepo, profRepo, validacaoRepo, storage, auditoria, encoder
        );

        Usuario alvo = mock(Usuario.class);
        when(alvo.getId()).thenReturn(4L);
        Usuario autor = new Usuario("equipe@cesmac.br", "hash", PerfilUsuario.EQUIPE_MULTIDISCIPLINAR, StatusCadastro.ATIVO);
        Responsavel responsavel = mock(Responsavel.class);
        when(responsavel.getId()).thenReturn(1L);

        when(usuarioRepo.findById(4L)).thenReturn(Optional.of(alvo));
        when(usuarioRepo.findByEmailIgnoreCase("equipe@cesmac.br")).thenReturn(Optional.of(autor));
        when(respRepo.findByUsuarioId(4L)).thenReturn(Optional.of(responsavel));
        when(alunoRepo.existsByResponsavelIdAndStatus(1L, StatusCadastro.ATIVO.getCodigo())).thenReturn(true);

        // Executar & Verificar
        assertThrows(
                RegraNegocioException.class,
                () -> service.alterarStatusUsuario(4L, new StatusTransicaoRequestDTO((short) 3), "equipe@cesmac.br")
        );
    }
}
