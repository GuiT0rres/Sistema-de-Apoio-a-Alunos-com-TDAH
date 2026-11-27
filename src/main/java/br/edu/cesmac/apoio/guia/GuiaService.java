package br.edu.cesmac.apoio.guia;

import br.edu.cesmac.apoio.autenticacao.Usuario;
import br.edu.cesmac.apoio.autenticacao.UsuarioRepository;
import br.edu.cesmac.apoio.comum.ArmazenamentoPrivadoService;
import br.edu.cesmac.apoio.comum.AuditoriaService;
import br.edu.cesmac.apoio.comum.RecursoNaoEncontradoException;
import br.edu.cesmac.apoio.comum.RegraNegocioException;
import java.util.List;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class GuiaService {

    private static final short STATUS_PUBLICADO = 2;

    private final GuiaOrientativoRepository guiaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ArmazenamentoPrivadoService armazenamentoService;
    private final AuditoriaService auditoriaService;

    public GuiaService(
            GuiaOrientativoRepository guiaRepository,
            UsuarioRepository usuarioRepository,
            ArmazenamentoPrivadoService armazenamentoService,
            AuditoriaService auditoriaService
    ) {
        this.guiaRepository = guiaRepository;
        this.usuarioRepository = usuarioRepository;
        this.armazenamentoService = armazenamentoService;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<GuiaResponseDTO> listarPublicados() {
        return guiaRepository.findByStatusPublicacaoOrderByAtualizadoEmDesc(STATUS_PUBLICADO).stream()
                .map(this::mapearDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<GuiaResponseDTO> listarTodos() {
        return guiaRepository.findAll().stream()
                .map(this::mapearDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public GuiaResponseDTO buscarPorId(Long guiaId) {
        GuiaOrientativo guia = guiaRepository.findById(guiaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Guia orientativo não encontrado."));
        return mapearDto(guia);
    }

    /**
     * Atualiza guia sem permitir Mass Assignment do autor e sem exclusão física (ADR 0004 / RF010).
     */
    @Transactional
    public GuiaResponseDTO atualizarGuia(
            Long guiaId,
            String titulo,
            Short categoriaTema,
            String conteudoTextual,
            Short statusPublicacao,
            MultipartFile ficheiroAnexo,
            String emailAutor
    ) {
        if (titulo == null || titulo.isBlank() || titulo.trim().length() > 200) {
            throw new RegraNegocioException("Informe um título válido de até 200 caracteres.");
        }
        if (categoriaTema == null || categoriaTema < 1 || categoriaTema > 3) {
            throw new RegraNegocioException("Categoria de tema inválida.");
        }
        if (conteudoTextual == null || conteudoTextual.isBlank()) {
            throw new RegraNegocioException("O conteúdo textual do guia é obrigatório.");
        }
        if (statusPublicacao == null || statusPublicacao < 1 || statusPublicacao > 3) {
            throw new RegraNegocioException("Status de publicação inválido.");
        }

        GuiaOrientativo guia = guiaRepository.findById(guiaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Guia orientativo não encontrado."));
        Usuario autor = usuarioRepository.findByEmailIgnoreCase(emailAutor)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário autenticado não encontrado."));

        guia.setTitulo(titulo.trim());
        guia.setCategoriaTema(categoriaTema);
        guia.setConteudoTextual(conteudoTextual.trim());
        guia.setStatusPublicacao(statusPublicacao);

        if (ficheiroAnexo != null && !ficheiroAnexo.isEmpty()) {
            String caminhoPrivado = armazenamentoService.salvarPdfPrivado("guias/" + guia.getId(), ficheiroAnexo);
            guia.setFicheiroAnexoPath(caminhoPrivado);
        }

        String operacao = statusPublicacao == 3 ? "ARQUIVAMENTO" : "UPDATE";
        auditoriaService.registrar(
                "GUIA_ORIENTATIVO",
                guia.getId(),
                operacao,
                "Guia " + guia.getCodigoExibicao() + " atualizado com status_publicacao=" + statusPublicacao + ".",
                autor.getId()
        );

        return mapearDto(guia);
    }

    @Transactional(readOnly = true)
    public InputStreamResource obterAnexoAutenticado(Long guiaId) {
        GuiaOrientativo guia = guiaRepository.findById(guiaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Guia orientativo não encontrado."));
        return armazenamentoService.abrirRecursoPrivado(guia.getFicheiroAnexoPath());
    }

    private GuiaResponseDTO mapearDto(GuiaOrientativo g) {
        return new GuiaResponseDTO(
                g.getId(),
                g.getCodigoExibicao(),
                g.getTitulo(),
                g.getCategoriaTema(),
                g.getConteudoTextual(),
                g.getAutor().getNomeCompleto(),
                g.getStatusPublicacao(),
                g.getAtualizadoEm()
        );
    }
}
