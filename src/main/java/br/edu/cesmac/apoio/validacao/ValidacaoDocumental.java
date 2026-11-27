package br.edu.cesmac.apoio.validacao;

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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "validacao_documental", schema = "apoio")
public class ValidacaoDocumental {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aluno_id", nullable = false, unique = true)
    private Aluno aluno;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profissional_validador_id")
    private Profissional profissionalValidador;

    @Column(name = "historico_escolar_path", length = 255)
    private String historicoEscolarPath;

    @Column(name = "laudo_psicologico_path", length = 255)
    private String laudoPsicologicoPath;

    @Column(name = "relatorio_orientacao_path", length = 255)
    private String relatorioOrientacaoPath;

    @Column(name = "documentos_enviados", nullable = false)
    private Short documentosEnviados;

    @Column(name = "etapa_documental", nullable = false, length = 25)
    private String etapaDocumental;

    @Column(name = "data_submissao")
    private LocalDateTime dataSubmissao;

    @Column(name = "parecer_validacao", columnDefinition = "TEXT")
    private String parecerValidacao;

    @Column(nullable = false)
    private Boolean aprovado;

    @Column(name = "bloqueado_edicao", nullable = false)
    private Boolean bloqueadoEdicao;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    protected ValidacaoDocumental() {
    }

    public ValidacaoDocumental(Aluno aluno) {
        this.aluno = aluno;
        this.documentosEnviados = 0;
        this.etapaDocumental = "AGUARDANDO_DOCUMENTOS";
        this.aprovado = false;
        this.bloqueadoEdicao = false;
        this.criadoEm = LocalDateTime.now();
        this.atualizadoEm = this.criadoEm;
    }

    public Long getId() {
        return id;
    }

    public Aluno getAluno() {
        return aluno;
    }

    public Profissional getProfissionalValidador() {
        return profissionalValidador;
    }

    public void setProfissionalValidador(Profissional profissionalValidador) {
        this.profissionalValidador = profissionalValidador;
    }

    public String getHistoricoEscolarPath() {
        return historicoEscolarPath;
    }

    public void setHistoricoEscolarPath(String historicoEscolarPath) {
        this.historicoEscolarPath = historicoEscolarPath;
    }

    public String getLaudoPsicologicoPath() {
        return laudoPsicologicoPath;
    }

    public void setLaudoPsicologicoPath(String laudoPsicologicoPath) {
        this.laudoPsicologicoPath = laudoPsicologicoPath;
    }

    public String getRelatorioOrientacaoPath() {
        return relatorioOrientacaoPath;
    }

    public void setRelatorioOrientacaoPath(String relatorioOrientacaoPath) {
        this.relatorioOrientacaoPath = relatorioOrientacaoPath;
    }

    public Short getDocumentosEnviados() {
        return documentosEnviados;
    }

    public void atualizarContagemDocumentos() {
        int count = 0;
        if (historicoEscolarPath != null && !historicoEscolarPath.isBlank()) {
            count++;
        }
        if (laudoPsicologicoPath != null && !laudoPsicologicoPath.isBlank()) {
            count++;
        }
        if (relatorioOrientacaoPath != null && !relatorioOrientacaoPath.isBlank()) {
            count++;
        }
        this.documentosEnviados = (short) count;
        if (count == 3) {
            this.etapaDocumental = "EM_ANALISE";
            this.dataSubmissao = LocalDateTime.now();
        } else {
            this.etapaDocumental = "AGUARDANDO_DOCUMENTOS";
        }
        this.atualizadoEm = LocalDateTime.now();
    }

    public String getEtapaDocumental() {
        return etapaDocumental;
    }

    public void setEtapaDocumental(String etapaDocumental) {
        this.etapaDocumental = etapaDocumental;
        this.atualizadoEm = LocalDateTime.now();
    }

    public LocalDateTime getDataSubmissao() {
        return dataSubmissao;
    }

    public String getParecerValidacao() {
        return parecerValidacao;
    }

    public void setParecerValidacao(String parecerValidacao) {
        this.parecerValidacao = parecerValidacao;
        this.atualizadoEm = LocalDateTime.now();
    }

    public Boolean getAprovado() {
        return aprovado;
    }

    public void setAprovado(Boolean aprovado) {
        this.aprovado = aprovado;
        this.atualizadoEm = LocalDateTime.now();
    }

    public Boolean getBloqueadoEdicao() {
        return bloqueadoEdicao;
    }

    public void setBloqueadoEdicao(Boolean bloqueadoEdicao) {
        this.bloqueadoEdicao = bloqueadoEdicao;
        this.atualizadoEm = LocalDateTime.now();
    }
}
