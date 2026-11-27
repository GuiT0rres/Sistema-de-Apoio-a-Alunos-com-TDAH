package br.edu.cesmac.apoio.cadastro;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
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
@RequestMapping("/api/equipe/usuarios")
@PreAuthorize("hasAnyRole('EQUIPE_MULTIDISCIPLINAR','ADMIN')")
public class GestaoUsuariosController {

    private final CadastroService cadastroService;

    public GestaoUsuariosController(CadastroService cadastroService) {
        this.cadastroService = cadastroService;
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResumoDTO>> listarUsuarios() {
        return ResponseEntity.ok(cadastroService.listarUsuarios());
    }

    @PostMapping("/{usuarioId}/contato")
    public ResponseEntity<Map<String, String>> atualizarContato(
            @PathVariable Long usuarioId,
            @Valid @RequestBody ContatoAtualizacaoRequestDTO request,
            Authentication authentication
    ) {
        cadastroService.atualizarContatoUsuario(usuarioId, request, authentication.getName());
        return ResponseEntity.ok(Map.of("message", "Contato autorizado atualizado e registrado na auditoria."));
    }

    @PostMapping("/{usuarioId}/status")
    public ResponseEntity<Map<String, String>> alterarStatus(
            @PathVariable Long usuarioId,
            @Valid @RequestBody StatusTransicaoRequestDTO request,
            Authentication authentication
    ) {
        cadastroService.alterarStatusUsuario(usuarioId, request, authentication.getName());
        return ResponseEntity.ok(Map.of("message", "Status atualizado logicamente sem exclusão física."));
    }
}
