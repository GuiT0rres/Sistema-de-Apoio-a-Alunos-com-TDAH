package br.edu.cesmac.apoio.conteudo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "conteudo_adaptado", schema = "apoio")
public class ConteudoAdaptado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(name = "tipo_midia", nullable = false)
    private Short tipoMidia; // 1:Vídeo, 2:PDF, 3:Jogo Educativo

    @Column(name = "foco_conteudo", nullable = false)
    private Short focoConteudo; // 1:TDAH, 2:Discalculia, 3:Geral

    @Column(name = "recurso_reproducao", nullable = false, length = 255)
    private String recursoReproducao;

    @Column(name = "componente_assistivo_vinculado", length = 100)
    private String componenteAssistivoVinculado;

    @Column(nullable = false)
    private Short status = 1; // 1:Ativo, 2:Inativo

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    protected ConteudoAdaptado() {
    }

    public ConteudoAdaptado(
            String titulo,
            Short tipoMidia,
            Short focoConteudo,
            String recursoReproducao,
            String componenteAssistivoVinculado,
            Short status
    ) {
        this.titulo = titulo;
        this.tipoMidia = tipoMidia;
        this.focoConteudo = focoConteudo;
        this.recursoReproducao = recursoReproducao;
        this.componenteAssistivoVinculado = componenteAssistivoVinculado;
        this.status = status != null ? status : (short) 1;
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

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public Short getTipoMidia() {
        return tipoMidia;
    }

    public void setTipoMidia(Short tipoMidia) {
        this.tipoMidia = tipoMidia;
    }

    public Short getFocoConteudo() {
        return focoConteudo;
    }

    public void setFocoConteudo(Short focoConteudo) {
        this.focoConteudo = focoConteudo;
    }

    public String getRecursoReproducao() {
        return recursoReproducao;
    }

    public void setRecursoReproducao(String recursoReproducao) {
        this.recursoReproducao = recursoReproducao;
    }

    public String getComponenteAssistivoVinculado() {
        return componenteAssistivoVinculado;
    }

    public void setComponenteAssistivoVinculado(String componenteAssistivoVinculado) {
        this.componenteAssistivoVinculado = componenteAssistivoVinculado;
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
