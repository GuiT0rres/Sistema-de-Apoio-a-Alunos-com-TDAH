package br.edu.cesmac.apoio.suporte;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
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
import org.springframework.web.multipart.MultipartFile;

@RestController
public class SuporteController {

    private final SuporteService suporteService;

    public SuporteController(SuporteService suporteService) {
        this.suporteService = suporteService;
    }

    @GetMapping("/api/suporte/chamados")
    @PreAuthorize("hasAnyRole('PAIS','CRIANCA','EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<List<ChamadoResponseDTO>> listarChamados(Authentication authentication) {
        return ResponseEntity.ok(suporteService.listarChamados(authentication.getName()));
    }

    @PostMapping("/api/suporte/chamados")
    @PreAuthorize("hasAnyRole('PAIS','CRIANCA','EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<Map<String, Object>> criarChamado(
            @Valid @RequestBody NovoChamadoRequestDTO dto,
            Authentication authentication
    ) {
        ChamadoResponseDTO criado = suporteService.criarChamado(authentication.getName(), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Pedido de orientação enviado à equipe multidisciplinar.",
                "chamado", criado
        ));
    }

    @GetMapping("/api/suporte/chamados/{id}/mensagens")
    @PreAuthorize("hasAnyRole('PAIS','CRIANCA','EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<List<MensagemSuporteResponseDTO>> listarMensagens(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(suporteService.listarMensagens(id, authentication.getName()));
    }

    @PostMapping("/api/suporte/chamados/{id}/mensagens")
    @PreAuthorize("hasAnyRole('PAIS','CRIANCA','EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<Map<String, Object>> adicionarMensagem(
            @PathVariable Long id,
            @RequestParam String mensagem,
            @RequestParam(required = false) MultipartFile anexoPdf,
            Authentication authentication
    ) {
        MensagemSuporteResponseDTO salva = suporteService.adicionarMensagem(
                id,
                mensagem,
                anexoPdf,
                authentication.getName()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Mensagem registrada no atendimento.",
                "mensagem", salva
        ));
    }

    @PostMapping("/api/suporte/chamados/{id}/status")
    @PreAuthorize("hasAnyRole('EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<Map<String, Object>> atualizarStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Short> payload,
            Authentication authentication
    ) {
        ChamadoResponseDTO atualizado = suporteService.atualizarStatus(
                id,
                payload.get("status"),
                authentication.getName()
        );
        return ResponseEntity.ok(Map.of(
                "message", "Status do atendimento atualizado com sucesso.",
                "chamado", atualizado
        ));
    }

    @GetMapping("/arquivos/suporte/mensagens/{mensagemId}/anexo")
    @PreAuthorize("hasAnyRole('PAIS','CRIANCA','EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<InputStreamResource> baixarAnexo(
            @PathVariable Long mensagemId,
            Authentication authentication
    ) {
        InputStreamResource resource = suporteService.obterAnexoMensagem(mensagemId, authentication.getName());
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"anexo-suporte-" + mensagemId + ".pdf\"")
                .body(resource);
    }
}
