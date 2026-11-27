package br.edu.cesmac.apoio.assistiva;

import br.edu.cesmac.apoio.cadastro.Aluno;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "preferencia_assistiva", schema = "apoio")
public class PreferenciaAssistiva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aluno_id", nullable = false, unique = true)
    private Aluno aluno;

    @Column(name = "alto_contraste", nullable = false)
    private boolean altoContraste;

    @Column(name = "fonte_espacamento", nullable = false)
    private Short fonteEspacamento = 1; // 1:Padrão, 2:Grande, 3:Maior

    @Column(name = "leitor_texto_voz", nullable = false)
    private boolean leitorTextoVoz;

    @Column(name = "suporte_visual_calculadora", nullable = false)
    private boolean suporteVisualCalculadora;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    protected PreferenciaAssistiva() {
    }

    public PreferenciaAssistiva(Aluno aluno) {
        this.aluno = aluno;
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

    public Aluno getAluno() {
        return aluno;
    }

    public boolean isAltoContraste() {
        return altoContraste;
    }

    public void setAltoContraste(boolean altoContraste) {
        this.altoContraste = altoContraste;
    }

    public Short getFonteEspacamento() {
        return fonteEspacamento;
    }

    public void setFonteEspacamento(Short fonteEspacamento) {
        this.fonteEspacamento = fonteEspacamento;
    }

    public boolean isLeitorTextoVoz() {
        return leitorTextoVoz;
    }

    public void setLeitorTextoVoz(boolean leitorTextoVoz) {
        this.leitorTextoVoz = leitorTextoVoz;
    }

    public boolean isSuporteVisualCalculadora() {
        return suporteVisualCalculadora;
    }

    public void setSuporteVisualCalculadora(boolean suporteVisualCalculadora) {
        this.suporteVisualCalculadora = suporteVisualCalculadora;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }
}
