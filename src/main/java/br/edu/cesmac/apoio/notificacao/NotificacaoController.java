package br.edu.cesmac.apoio.notificacao;

import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notificacoes")
public class NotificacaoController {

    private final NotificacaoService notificacaoService;

    public NotificacaoController(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CRIANCA','PAIS','EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<List<NotificacaoResponseDTO>> listar(Authentication authentication) {
        return ResponseEntity.ok(notificacaoService.listarDoUsuario(authentication.getName()));
    }

    @PostMapping("/{id}/lida")
    @PreAuthorize("hasAnyRole('CRIANCA','PAIS','EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<NotificacaoResponseDTO> marcarComoLida(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(notificacaoService.marcarComoLida(id, authentication.getName()));
    }

    @PostMapping("/ocultar-antigas")
    @PreAuthorize("hasAnyRole('CRIANCA','PAIS','EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<Map<String, Object>> ocultarAntigas(Authentication authentication) {
        int ocultadas = notificacaoService.ocultarAntigas(authentication.getName());
        return ResponseEntity.ok(Map.of(
                "message", ocultadas > 0
                        ? ocultadas + " notificações lidas foram ocultadas do painel."
                        : "Não há notificações lidas para ocultar.",
                "ocultadas", ocultadas
        ));
    }
}
