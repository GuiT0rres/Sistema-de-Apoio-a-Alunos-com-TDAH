package br.edu.cesmac.apoio.agendamento;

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
@Table(name = "agendamento_sessao", schema = "apoio")
public class AgendamentoSessao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "solicitante_usuario_id", nullable = false)
    private Usuario solicitanteUsuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aluno_id", nullable = false)
    private Aluno aluno;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profissional_id", nullable = false)
    private Profissional profissional;

    @Column(name = "data_hora_sessao", nullable = false)
    private LocalDateTime dataHoraSessao;

    @Column(name = "link_sala_virtual", nullable = false, length = 255)
    private String linkSalaVirtual;

    @Column(nullable = false)
    private Short status = 1; // 1:Solicitado, 2:Confirmado, 3:Realizado, 4:Cancelado

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    protected AgendamentoSessao() {
    }

    public AgendamentoSessao(
            Usuario solicitanteUsuario,
            Aluno aluno,
            Profissional profissional,
            LocalDateTime dataHoraSessao,
            String linkSalaVirtual
    ) {
        this.solicitanteUsuario = solicitanteUsuario;
        this.aluno = aluno;
        this.profissional = profissional;
        this.dataHoraSessao = dataHoraSessao;
        this.linkSalaVirtual = linkSalaVirtual;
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

    public Usuario getSolicitanteUsuario() {
        return solicitanteUsuario;
    }

    public Aluno getAluno() {
        return aluno;
    }

    public Profissional getProfissional() {
        return profissional;
    }

    public LocalDateTime getDataHoraSessao() {
        return dataHoraSessao;
    }

    public void setDataHoraSessao(LocalDateTime dataHoraSessao) {
        this.dataHoraSessao = dataHoraSessao;
    }

    public String getLinkSalaVirtual() {
        return linkSalaVirtual;
    }

    public void setLinkSalaVirtual(String linkSalaVirtual) {
        this.linkSalaVirtual = linkSalaVirtual;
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
