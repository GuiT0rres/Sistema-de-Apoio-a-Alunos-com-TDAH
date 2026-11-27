package br.edu.cesmac.apoio.guia;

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
@Table(name = "guia_orientativo", schema = "apoio")
public class GuiaOrientativo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_exibicao", nullable = false, unique = true, length = 20)
    private String codigoExibicao;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(name = "categoria_tema", nullable = false)
    private Short categoriaTema;

    @Column(name = "conteudo_textual", nullable = false, columnDefinition = "TEXT")
    private String conteudoTextual;

    @Column(name = "ficheiro_anexo_path", length = 255)
    private String ficheiroAnexoPath;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "autor_prof_id", nullable = false)
    private Profissional autor;

    @Column(name = "status_publicacao", nullable = false)
    private Short statusPublicacao;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    protected GuiaOrientativo() {
    }

    public Long getId() {
        return id;
    }

    public String getCodigoExibicao() {
        return codigoExibicao;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
        this.atualizadoEm = LocalDateTime.now();
    }

    public Short getCategoriaTema() {
        return categoriaTema;
    }

    public void setCategoriaTema(Short categoriaTema) {
        this.categoriaTema = categoriaTema;
        this.atualizadoEm = LocalDateTime.now();
    }

    public String getConteudoTextual() {
        return conteudoTextual;
    }

    public void setConteudoTextual(String conteudoTextual) {
        this.conteudoTextual = conteudoTextual;
        this.atualizadoEm = LocalDateTime.now();
    }

    public String getFicheiroAnexoPath() {
        return ficheiroAnexoPath;
    }

    public void setFicheiroAnexoPath(String ficheiroAnexoPath) {
        this.ficheiroAnexoPath = ficheiroAnexoPath;
        this.atualizadoEm = LocalDateTime.now();
    }

    public Profissional getAutor() {
        return autor;
    }

    public Short getStatusPublicacao() {
        return statusPublicacao;
    }

    public void setStatusPublicacao(Short statusPublicacao) {
        this.statusPublicacao = statusPublicacao;
        this.atualizadoEm = LocalDateTime.now();
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }
}
