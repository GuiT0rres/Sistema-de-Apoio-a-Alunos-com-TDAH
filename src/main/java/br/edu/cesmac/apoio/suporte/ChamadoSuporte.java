package br.edu.cesmac.apoio.suporte;

import br.edu.cesmac.apoio.autenticacao.Usuario;
import br.edu.cesmac.apoio.cadastro.Aluno;
import br.edu.cesmac.apoio.cadastro.Profissional;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "chamado_suporte", schema = "apoio")
public class ChamadoSuporte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "remetente_usuario_id", nullable = false)
    private Usuario remetenteUsuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aluno_id", nullable = false)
    private Aluno aluno;

    @Column(name = "especialidade_alvo", nullable = false)
    private Short especialidadeAlvo; // 1:Psicologia, 2:Pediatria, 3:Outros Especialistas

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profissional_designado_id")
    private Profissional profissionalDesignado;

    @Column(nullable = false, length = 200)
    private String assunto;

    @Column(nullable = false)
    private Short status = 1; // 1:Aberto, 2:Em Atendimento, 3:Concluído

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    protected ChamadoSuporte() {
    }

    public ChamadoSuporte(
            Usuario remetenteUsuario,
            Aluno aluno,
            Short especialidadeAlvo,
            String assunto
    ) {
        this.remetenteUsuario = remetenteUsuario;
        this.aluno = aluno;
        this.especialidadeAlvo = especialidadeAlvo;
        this.assunto = assunto;
    }

    @PrePersist
    void prePersist() {
        LocalDateTime agora = LocalDateTime.now();
        this.criadoEm = agora;
        this.atualizadoEm = agora;
    }

    @PreUpdate
    void preUpdate() {
        this.atualizadoEm = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Usuario getRemetenteUsuario() {
        return remetenteUsuario;
    }

    public Aluno getAluno() {
        return aluno;
    }

    public Short getEspecialidadeAlvo() {
        return especialidadeAlvo;
    }

    public Profissional getProfissionalDesignado() {
        return profissionalDesignado;
    }

    public void setProfissionalDesignado(Profissional profissionalDesignado) {
        this.profissionalDesignado = profissionalDesignado;
    }

    public String getAssunto() {
        return assunto;
    }

    public Short getStatus() {
        return status;
    }

    public void setStatus(Short status) {
        this.status = status;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }
}
