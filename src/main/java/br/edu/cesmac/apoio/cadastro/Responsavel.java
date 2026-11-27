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
@Table(name = "responsavel", schema = "apoio")
public class Responsavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    @Column(nullable = false, unique = true, length = 14)
    private String cpf;

    @Column(name = "nome_completo", nullable = false, length = 160)
    private String nomeCompleto;

    @Column(nullable = false, length = 15)
    private String contato;

    @Column(nullable = false, length = 9)
    private String cep;

    @Column(nullable = false, length = 160)
    private String logradouro;

    @Column(nullable = false, length = 20)
    private String numero;

    @Column(nullable = false, length = 100)
    private String bairro;

    @Column(nullable = false, length = 100)
    private String municipio;

    @Column(nullable = false, length = 2)
    private String uf;

    @Column(name = "consentimento_lgpd_eca", nullable = false)
    private Boolean consentimentoLgpdEca;

    @Column(nullable = false)
    private Short status;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    protected Responsavel() {
    }

    public Responsavel(
            Usuario usuario,
            String cpf,
            String nomeCompleto,
            String contato,
            String cep,
            String logradouro,
            String numero,
            String bairro,
            String municipio,
            String uf,
            boolean consentimentoLgpdEca
    ) {
        this.usuario = usuario;
        this.cpf = cpf;
        this.nomeCompleto = nomeCompleto;
        this.contato = contato;
        this.cep = cep;
        this.logradouro = logradouro;
        this.numero = numero;
        this.bairro = bairro;
        this.municipio = municipio;
        this.uf = uf;
        this.consentimentoLgpdEca = consentimentoLgpdEca;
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

    public String getCpf() {
        return cpf;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public String getContato() {
        return contato;
    }

    public Short getStatus() {
        return status;
    }

    public void setStatus(Short status) {
        this.status = status;
        this.atualizadoEm = LocalDateTime.now();
    }
}
