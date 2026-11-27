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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "profissional", schema = "apoio")
public class Profissional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    @Column(name = "nome_completo", nullable = false, length = 160)
    private String nomeCompleto;

    @Column(nullable = false, unique = true, length = 14)
    private String cpf;

    @Column(name = "email_profissional", nullable = false, unique = true, length = 180)
    private String emailProfissional;

    @Column(name = "conselho_uf", nullable = false, length = 30)
    private String conselhoUf;

    @Column(name = "registro_profissional", nullable = false, unique = true, length = 40)
    private String registroProfissional;

    @Column(nullable = false)
    private Short especialidade;

    @Column(nullable = false, length = 15)
    private String contato;

    @Column(name = "declaracao_veracidade", nullable = false)
    private Boolean declaracaoVeracidade;

    @Column(nullable = false)
    private Short status;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    protected Profissional() {
    }

    public Profissional(
            Usuario usuario,
            String nomeCompleto,
            String cpf,
            String emailProfissional,
            String conselhoUf,
            String registroProfissional,
            Short especialidade,
            String contato,
            boolean declaracaoVeracidade
    ) {
        this.usuario = usuario;
        this.nomeCompleto = nomeCompleto;
        this.cpf = cpf;
        this.emailProfissional = emailProfissional;
        this.conselhoUf = conselhoUf;
        this.registroProfissional = registroProfissional;
        this.especialidade = especialidade;
        this.contato = contato;
        this.declaracaoVeracidade = declaracaoVeracidade;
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

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public String getEmailProfissional() {
        return emailProfissional;
    }

    public void setEmailProfissional(String emailProfissional) {
        this.emailProfissional = emailProfissional;
        this.atualizadoEm = LocalDateTime.now();
    }

    public String getRegistroProfissional() {
        return registroProfissional;
    }

    public Short getEspecialidade() {
        return especialidade;
    }

    public Short getStatus() {
        return status;
    }

    public void setStatus(Short status) {
        this.status = status;
        this.atualizadoEm = LocalDateTime.now();
    }
}
