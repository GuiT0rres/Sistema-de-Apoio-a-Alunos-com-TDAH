package br.edu.cesmac.apoio.validacao;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ValidacaoController {

    private final ValidacaoService validacaoService;

    public ValidacaoController(ValidacaoService validacaoService) {
        this.validacaoService = validacaoService;
    }

    @GetMapping("/api/equipe/validacoes")
    @PreAuthorize("hasAnyRole('EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<List<FilaValidacaoItemDTO>> listarFila(
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) Short statusConta,
            @RequestParam(required = false) String etapaDocumental
    ) {
        return ResponseEntity.ok(validacaoService.listarFila(busca, statusConta, etapaDocumental));
    }

    @GetMapping("/api/equipe/validacoes/profissionais")
    @PreAuthorize("hasAnyRole('EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<List<FilaProfissionalItemDTO>> listarFilaProfissionais(
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) Short statusConta
    ) {
        return ResponseEntity.ok(validacaoService.listarFilaProfissionais(busca, statusConta));
    }

    @GetMapping("/api/equipe/validacoes/{alunoId}")
    @PreAuthorize("hasAnyRole('EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<AnaliseCadastroDTO> buscarDetalheAnalise(@PathVariable Long alunoId) {
        return ResponseEntity.ok(validacaoService.buscarDetalheAnalise(alunoId));
    }

    @PostMapping("/api/equipe/validacoes/{alunoId}/decisao")
    @PreAuthorize("hasAnyRole('EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<Map<String, String>> registrarDecisao(
            @PathVariable Long alunoId,
            @Valid @RequestBody DecisaoValidacaoRequestDTO request,
            Authentication authentication
    ) {
        String mensagem = validacaoService.registrarDecisao(alunoId, request, authentication.getName());
        return ResponseEntity.ok(Map.of("message", mensagem));
    }

    @GetMapping("/arquivos/documentos/{alunoId}/{tipo}")
    @PreAuthorize("hasAnyRole('PAIS','EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<InputStreamResource> baixarDocumento(
            @PathVariable Long alunoId,
            @PathVariable String tipo,
            Authentication authentication
    ) {
        InputStreamResource resource = validacaoService.obterDocumentoAutenticado(
                alunoId,
                tipo,
                authentication.getName()
        );
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + tipo + ".pdf\"")
                .body(resource);
    }
}
