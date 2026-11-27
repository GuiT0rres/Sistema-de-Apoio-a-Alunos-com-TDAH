package br.edu.cesmac.apoio.notificacao;

import br.edu.cesmac.apoio.autenticacao.Usuario;
import br.edu.cesmac.apoio.autenticacao.UsuarioRepository;
import br.edu.cesmac.apoio.comum.AcessoNegadoPerfilException;
import br.edu.cesmac.apoio.comum.AuditoriaService;
import br.edu.cesmac.apoio.comum.RecursoNaoEncontradoException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificacaoService {

    private final NotificacaoRepository notificacaoRepository;
    private final UsuarioRepository usuarioRepository;
    private final AuditoriaService auditoriaService;

    public NotificacaoService(
            NotificacaoRepository notificacaoRepository,
            UsuarioRepository usuarioRepository,
            AuditoriaService auditoriaService
    ) {
        this.notificacaoRepository = notificacaoRepository;
        this.usuarioRepository = usuarioRepository;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<NotificacaoResponseDTO> listarDoUsuario(String emailUsuario) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailUsuario)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário autenticado não encontrado."));
        return notificacaoRepository
                .findByDestinatarioUsuarioIdAndOcultadaFalseOrderByEnviadoEmDesc(usuario.getId())
                .stream()
                .map(NotificacaoResponseDTO::fromEntity)
                .toList();
    }

    @Transactional
    public NotificacaoResponseDTO marcarComoLida(Long notificacaoId, String emailUsuario) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailUsuario)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário autenticado não encontrado."));
        Notificacao notificacao = notificacaoRepository.findById(notificacaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Notificação não encontrada."));

        if (!notificacao.getDestinatarioUsuario().getId().equals(usuario.getId())) {
            throw new AcessoNegadoPerfilException("Você não tem permissão para alterar esta notificação.");
        }

        notificacao.setStatusLeitura(true);
        return NotificacaoResponseDTO.fromEntity(notificacaoRepository.save(notificacao));
    }

    @Transactional
    public int ocultarAntigas(String emailUsuario) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailUsuario)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário autenticado não encontrado."));
        List<Notificacao> lidas = notificacaoRepository
                .findByDestinatarioUsuarioIdAndStatusLeituraTrueAndOcultadaFalse(usuario.getId());

        for (Notificacao item : lidas) {
            item.setOcultada(true);
        }
        notificacaoRepository.saveAll(lidas);

        if (!lidas.isEmpty()) {
            auditoriaService.registrar(
                    "NOTIFICACAO",
                    usuario.getId(),
                    "HIDE_READ",
                    "Ocultadas " + lidas.size() + " notificações lidas sem exclusão física (ADR 0004).",
                    usuario.getId()
            );
        }
        return lidas.size();
    }
}
