package br.edu.cesmac.apoio.assistiva;

import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/assistiva/preferencias")
public class PreferenciaAssistivaController {

    private final PreferenciaAssistivaService preferenciaService;

    public PreferenciaAssistivaController(PreferenciaAssistivaService preferenciaService) {
        this.preferenciaService = preferenciaService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CRIANCA','PAIS','EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<PreferenciaAssistivaDTO> obter(Authentication authentication) {
        return ResponseEntity.ok(preferenciaService.obterPreferencias(authentication.getName()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('CRIANCA','PAIS')")
    public ResponseEntity<Map<String, Object>> salvar(
            @Valid @RequestBody PreferenciaAssistivaDTO dto,
            Authentication authentication
    ) {
        PreferenciaAssistivaDTO salvas = preferenciaService.salvarPreferencias(authentication.getName(), dto);
        return ResponseEntity.ok(Map.of(
                "message", "Preferências assistivas salvas com sucesso.",
                "preferencias", salvas
        ));
    }
}
