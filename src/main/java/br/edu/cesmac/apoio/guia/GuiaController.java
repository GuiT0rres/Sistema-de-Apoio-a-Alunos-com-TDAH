package br.edu.cesmac.apoio.guia;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class GuiaController {

    private final GuiaService guiaService;

    public GuiaController(GuiaService guiaService) {
        this.guiaService = guiaService;
    }

    @GetMapping("/api/guias")
    @PreAuthorize("hasAnyRole('PAIS','EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<List<GuiaResponseDTO>> listarPublicados() {
        return ResponseEntity.ok(guiaService.listarPublicados());
    }

    @GetMapping("/api/equipe/guias")
    @PreAuthorize("hasAnyRole('EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<List<GuiaResponseDTO>> listarTodosEquipe() {
        return ResponseEntity.ok(guiaService.listarTodos());
    }

    @GetMapping("/api/equipe/guias/{id}")
    @PreAuthorize("hasAnyRole('EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<GuiaResponseDTO> buscarGuia(@PathVariable Long id) {
        return ResponseEntity.ok(guiaService.buscarPorId(id));
    }

    @PostMapping("/api/equipe/guias/{id}")
    @PreAuthorize("hasAnyRole('EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<Map<String, Object>> atualizarGuia(
            @PathVariable Long id,
            @RequestParam String titulo,
            @RequestParam Short categoriaTema,
            @RequestParam String conteudoTextual,
            @RequestParam Short statusPublicacao,
            @RequestParam(required = false) MultipartFile ficheiroAnexo,
            Authentication authentication
    ) {
        GuiaResponseDTO atualizado = guiaService.atualizarGuia(
                id,
                titulo,
                categoriaTema,
                conteudoTextual,
                statusPublicacao,
                ficheiroAnexo,
                authentication.getName()
        );
        return ResponseEntity.ok(Map.of(
                "message", "Alterações salvas e registradas na trilha de auditoria.",
                "guia", atualizado
        ));
    }

    @GetMapping("/arquivos/guias/{id}/anexo")
    @PreAuthorize("hasAnyRole('PAIS','EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<InputStreamResource> baixarAnexo(@PathVariable Long id) {
        InputStreamResource resource = guiaService.obterAnexoAutenticado(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"guia-" + id + ".pdf\"")
                .body(resource);
    }
}
