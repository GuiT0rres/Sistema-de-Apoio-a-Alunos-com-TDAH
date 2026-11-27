package br.edu.cesmac.apoio.cadastro;

import br.edu.cesmac.apoio.autenticacao.Usuario;
import br.edu.cesmac.apoio.comum.StatusCadastro;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "aluno", schema = "apoio")
public class Aluno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "responsavel_id", nullable = false)
    private Responsavel responsavel;

    @Column(nullable = false, length = 160)
    private String nome;

    @Column(name = "data_nascimento", nullable = false)
    private LocalDate dataNascimento;

    @Column(name = "ano_escolar", nullable = false)
    private Short anoEscolar;

    @Column(name = "condicao_apoio", nullable = false, length = 20)
    private String condicaoApoio;

    @Column(name = "email_responsavel", nullable = false, length = 180)
    private String emailResponsavel;

    @Column(nullable = false)
    private Short status;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    protected Aluno() {
    }

    public Aluno(
            Usuario usuario,
            Responsavel responsavel,
            String nome,
            LocalDate dataNascimento,
            Short anoEscolar,
            String condicaoApoio,
            String emailResponsavel
    ) {
        this.usuario = usuario;
        this.responsavel = responsavel;
        this.nome = nome;
        this.dataNascimento = dataNascimento;
        this.anoEscolar = anoEscolar;
        this.condicaoApoio = condicaoApoio;
        this.emailResponsavel = emailResponsavel;
        this.status = StatusCadastro.PENDENTE_APROVACAO.getCodigo();
        this.criadoEm = LocalDateTime.now();
        this.atualizadoEm = this.criadoEm;
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Responsavel getResponsavel() {
        return responsavel;
    }

    public String getNome() {
        return nome;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public Short getAnoEscolar() {
        return anoEscolar;
    }

    public String getEmailResponsavel() {
        return emailResponsavel;
    }

    public Short getStatus() {
        return status;
    }

    public void setStatus(Short status) {
        this.status = status;
        this.atualizadoEm = LocalDateTime.now();
    }
}
