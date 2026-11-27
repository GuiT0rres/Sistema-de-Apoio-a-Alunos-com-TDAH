package br.edu.cesmac.apoio.agendamento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.cesmac.apoio.autenticacao.Usuario;
import br.edu.cesmac.apoio.autenticacao.UsuarioRepository;
import br.edu.cesmac.apoio.cadastro.Aluno;
import br.edu.cesmac.apoio.cadastro.AlunoRepository;
import br.edu.cesmac.apoio.cadastro.Profissional;
import br.edu.cesmac.apoio.cadastro.ProfissionalRepository;
import br.edu.cesmac.apoio.cadastro.ResponsavelRepository;
import br.edu.cesmac.apoio.comum.AuditoriaService;
import br.edu.cesmac.apoio.comum.PerfilUsuario;
import br.edu.cesmac.apoio.comum.RegraNegocioException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AgendamentoServiceTest {

    @Mock
    private AgendamentoSessaoRepository agendamentoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private AlunoRepository alunoRepository;

    @Mock
    private ResponsavelRepository responsavelRepository;

    @Mock
    private ProfissionalRepository profissionalRepository;

    @Mock
    private AuditoriaService auditoriaService;

    private Clock clockFixo;
    private AgendamentoService service;

    @BeforeEach
    void setUp() {
        clockFixo = Clock.fixed(Instant.parse("2026-11-27T12:00:00Z"), ZoneOffset.UTC);
        service = new AgendamentoService(
                agendamentoRepository,
                usuarioRepository,
                alunoRepository,
                responsavelRepository,
                profissionalRepository,
                auditoriaService,
                clockFixo
        );
    }

    @Test
    void deveBloquearCancelamentoComMenosDe24HorasDeAntecedencia() {
        Usuario solicitante = mock(Usuario.class);
        when(solicitante.getId()).thenReturn(10L);
        when(solicitante.getPerfil()).thenReturn(PerfilUsuario.PAIS);
        when(usuarioRepository.findByEmailIgnoreCase("resp@cesmac.edu.br")).thenReturn(Optional.of(solicitante));

        AgendamentoSessao agendamento = mock(AgendamentoSessao.class);
        when(agendamento.getSolicitanteUsuario()).thenReturn(solicitante);
        when(agendamento.getDataHoraSessao()).thenReturn(LocalDateTime.of(2026, 11, 28, 6, 0)); // 18h depois
        when(agendamentoRepository.findById(5L)).thenReturn(Optional.of(agendamento));

        AtualizarAgendamentoRequestDTO dto = new AtualizarAgendamentoRequestDTO((short) 4, null, null);

        assertThrows(RegraNegocioException.class, () ->
                service.atualizarStatusOuReagendar(5L, dto, "resp@cesmac.edu.br"));
        verify(agendamentoRepository, never()).save(any());
    }

    @Test
    void devePermitirCancelamentoLogicoComMaisDe24HorasESemDeleteFisico() {
        Usuario solicitante = mock(Usuario.class);
        when(solicitante.getId()).thenReturn(10L);
        when(solicitante.getPerfil()).thenReturn(PerfilUsuario.PAIS);
        when(usuarioRepository.findByEmailIgnoreCase("resp@cesmac.edu.br")).thenReturn(Optional.of(solicitante));

        Aluno aluno = mock(Aluno.class);
        when(aluno.getId()).thenReturn(20L);
        when(aluno.getNome()).thenReturn("Ana Clara");

        Profissional prof = mock(Profissional.class);
        when(prof.getId()).thenReturn(30L);
        when(prof.getNomeCompleto()).thenReturn("Beatriz Lima");
        when(prof.getEspecialidade()).thenReturn((short) 1);

        AgendamentoSessao agendamento = new AgendamentoSessao(
                solicitante,
                aluno,
                prof,
                LocalDateTime.of(2026, 11, 29, 15, 0), // 51h depois
                "https://meet.cesmac.edu.br/apoio-12345678"
        );
        when(agendamentoRepository.findById(5L)).thenReturn(Optional.of(agendamento));
        when(agendamentoRepository.save(any(AgendamentoSessao.class))).thenAnswer(inv -> inv.getArgument(0));

        AtualizarAgendamentoRequestDTO dto = new AtualizarAgendamentoRequestDTO((short) 4, null, null);
        AgendamentoResponseDTO resposta = service.atualizarStatusOuReagendar(5L, dto, "resp@cesmac.edu.br");

        assertEquals((short) 4, resposta.status());
        assertEquals("Cancelado", resposta.statusRotulo());
        verify(agendamentoRepository, never()).delete(any());
        verify(auditoriaService).registrar(any(), any(), any(), any(), any());
    }
}
