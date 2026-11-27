package br.edu.cesmac.apoio.notificacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.cesmac.apoio.autenticacao.Usuario;
import br.edu.cesmac.apoio.autenticacao.UsuarioRepository;
import br.edu.cesmac.apoio.comum.AcessoNegadoPerfilException;
import br.edu.cesmac.apoio.comum.AuditoriaService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificacaoServiceTest {

    @Mock
    private NotificacaoRepository notificacaoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private AuditoriaService auditoriaService;

    private NotificacaoService service;

    @BeforeEach
    void setUp() {
        service = new NotificacaoService(notificacaoRepository, usuarioRepository, auditoriaService);
    }

    @Test
    void deveBloquearLeituraDeNotificacaoDeOutroUsuario() {
        Usuario logado = mock(Usuario.class);
        when(logado.getId()).thenReturn(1L);
        when(usuarioRepository.findByEmailIgnoreCase("a@cesmac.edu.br")).thenReturn(Optional.of(logado));

        Usuario outro = mock(Usuario.class);
        when(outro.getId()).thenReturn(2L);

        Notificacao notificacao = new Notificacao(outro, (short) 1, "Aviso", "Texto curto");
        when(notificacaoRepository.findById(99L)).thenReturn(Optional.of(notificacao));

        assertThrows(AcessoNegadoPerfilException.class, () ->
                service.marcarComoLida(99L, "a@cesmac.edu.br"));
    }

    @Test
    void deveOcultarNotificacoesLidasSemDeleteFisico() {
        Usuario logado = mock(Usuario.class);
        when(logado.getId()).thenReturn(1L);
        when(usuarioRepository.findByEmailIgnoreCase("a@cesmac.edu.br")).thenReturn(Optional.of(logado));

        Notificacao lida = new Notificacao(logado, (short) 2, "Resposta", "Sua dúvida foi respondida.");
        lida.setStatusLeitura(true);

        when(notificacaoRepository.findByDestinatarioUsuarioIdAndStatusLeituraTrueAndOcultadaFalse(1L))
                .thenReturn(List.of(lida));

        int total = service.ocultarAntigas("a@cesmac.edu.br");

        assertEquals(1, total);
        assertTrue(lida.isOcultada());
        verify(notificacaoRepository, never()).delete(any());
        verify(auditoriaService).registrar(any(), any(), any(), any(), any());
    }
}
