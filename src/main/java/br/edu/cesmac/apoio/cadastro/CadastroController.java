package br.edu.cesmac.apoio.cadastro;

import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/cadastro")
public class CadastroController {

    private final CadastroService cadastroService;

    public CadastroController(CadastroService cadastroService) {
        this.cadastroService = cadastroService;
    }

    @PostMapping("/responsavel")
    public ResponseEntity<Map<String, Object>> cadastrarResponsavel(
            @Valid @RequestBody ResponsavelCadastroRequestDTO request
    ) {
        Long responsavelId = cadastroService.cadastrarResponsavel(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "responsavelId", responsavelId,
                "message", "Responsável cadastrado com status Pendente de Aprovação."
        ));
    }

    @PostMapping("/aluno")
    public ResponseEntity<Map<String, Object>> cadastrarAluno(
            @RequestParam(defaultValue = "1") Long responsavelId,
            @RequestParam String nome,
            @RequestParam String dataNascimento,
            @RequestParam Short anoEscolar,
            @RequestParam(required = false) MultipartFile historicoEscolar,
            @RequestParam(required = false) MultipartFile laudoPsicologico,
            @RequestParam(required = false) MultipartFile relatorioPsicologicoOrientacao
    ) {
        Long alunoId = cadastroService.cadastrarAlunoEDocumentos(
                responsavelId,
                nome,
                dataNascimento,
                anoEscolar,
                historicoEscolar,
                laudoPsicologico,
                relatorioPsicologicoOrientacao
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "alunoId", alunoId,
                "message", "Cadastro do aluno e documentos enviados para análise da equipe."
        ));
    }

    @PostMapping("/profissional")
    public ResponseEntity<Map<String, Object>> cadastrarProfissional(
            @Valid @RequestBody ProfissionalCadastroRequestDTO request
    ) {
        Long profissionalId = cadastroService.cadastrarProfissional(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "profissionalId", profissionalId,
                "message", "Cadastro profissional registrado com status Pendente de Aprovação."
        ));
    }
}
