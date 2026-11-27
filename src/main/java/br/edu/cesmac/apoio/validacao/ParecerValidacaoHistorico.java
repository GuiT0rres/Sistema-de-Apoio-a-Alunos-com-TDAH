package br.edu.cesmac.apoio.validacao;

import br.edu.cesmac.apoio.cadastro.Profissional;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "parecer_validacao_historico", schema = "apoio")
public class ParecerValidacaoHistorico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "validacao_id", nullable = false)
    private ValidacaoDocumental validacao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profissional_id", nullable = false)
    private Profissional profissional;

    @Column(nullable = false, length = 20)
    private String decisao;

    @Column(name = "parecer_texto", nullable = false, columnDefinition = "TEXT")
    private String parecerTexto;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    protected ParecerValidacaoHistorico() {
    }

    public ParecerValidacaoHistorico(
            ValidacaoDocumental validacao,
            Profissional profissional,
            String decisao,
            String parecerTexto
    ) {
        this.validacao = validacao;
        this.profissional = profissional;
        this.decisao = decisao;
        this.parecerTexto = parecerTexto;
        this.criadoEm = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getDecisao() {
        return decisao;
    }

    public String getParecerTexto() {
        return parecerTexto;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }
}
