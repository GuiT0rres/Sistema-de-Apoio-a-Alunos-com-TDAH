package br.edu.cesmac.apoio.agendamento;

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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/agendamentos")
public class AgendamentoController {

    private final AgendamentoService agendamentoService;

    public AgendamentoController(AgendamentoService agendamentoService) {
        this.agendamentoService = agendamentoService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PAIS','CRIANCA','EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<List<AgendamentoResponseDTO>> listar(Authentication authentication) {
        return ResponseEntity.ok(agendamentoService.listarAgendamentos(authentication.getName()));
    }

    @GetMapping("/profissionais")
    @PreAuthorize("hasAnyRole('PAIS','CRIANCA','EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<List<ProfissionalDisponivelDTO>> listarProfissionaisAtivos() {
        return ResponseEntity.ok(agendamentoService.listarProfissionaisAtivos());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PAIS','CRIANCA','EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<Map<String, Object>> solicitar(
            @Valid @RequestBody NovoAgendamentoRequestDTO dto,
            Authentication authentication
    ) {
        AgendamentoResponseDTO criado = agendamentoService.solicitarAgendamento(authentication.getName(), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Sessão virtual solicitada com sucesso.",
                "agendamento", criado
        ));
    }

    @PostMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('PAIS','CRIANCA','EQUIPE_MULTIDISCIPLINAR','ADMIN')")
    public ResponseEntity<Map<String, Object>> atualizarStatus(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarAgendamentoRequestDTO dto,
            Authentication authentication
    ) {
        AgendamentoResponseDTO atualizado = agendamentoService.atualizarStatusOuReagendar(
                id,
                dto,
                authentication.getName()
        );
        return ResponseEntity.ok(Map.of(
                "message", "Agendamento atualizado com sucesso.",
                "agendamento", atualizado
        ));
    }
}
