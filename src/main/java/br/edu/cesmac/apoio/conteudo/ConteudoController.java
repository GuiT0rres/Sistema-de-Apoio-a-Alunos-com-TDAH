package br.edu.cesmac.apoio.conteudo;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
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
public class ConteudoController {

    private final ConteudoService conteudoService;

    public ConteudoController(ConteudoService conteudoService) {
        this.conteudoService = conteudoService;
    }

    @GetMapping("/api/materiais")
    @PreAuthorize("hasAnyRole('CRIANCA','PAIS','EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<List<ConteudoResponseDTO>> listarAtivos(
            @RequestParam(required = false) Short foco,
            @RequestParam(required = false) Short tipoMidia
    ) {
        return ResponseEntity.ok(conteudoService.listarAtivos(foco, tipoMidia));
    }

    @GetMapping("/api/equipe/materiais")
    @PreAuthorize("hasAnyRole('EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<List<ConteudoResponseDTO>> listarTodos() {
        return ResponseEntity.ok(conteudoService.listarTodos());
    }

    @GetMapping("/api/equipe/materiais/{id}")
    @PreAuthorize("hasAnyRole('EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<ConteudoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(conteudoService.buscarPorId(id));
    }

    @PostMapping("/api/equipe/materiais")
    @PreAuthorize("hasAnyRole('EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<Map<String, Object>> criar(
            @Valid @RequestBody ConteudoRequestDTO dto,
            Authentication authentication
    ) {
        ConteudoResponseDTO criado = conteudoService.criar(dto, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Material adaptado salvo no catálogo com sucesso.",
                "material", criado
        ));
    }

    @PostMapping("/api/equipe/materiais/{id}")
    @PreAuthorize("hasAnyRole('EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<Map<String, Object>> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ConteudoRequestDTO dto,
            Authentication authentication
    ) {
        ConteudoResponseDTO atualizado = conteudoService.atualizar(id, dto, authentication.getName());
        return ResponseEntity.ok(Map.of(
                "message", "Alterações do material salvas e registradas em auditoria.",
                "material", atualizado
        ));
    }
}
