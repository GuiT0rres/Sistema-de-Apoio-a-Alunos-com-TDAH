package br.edu.cesmac.apoio.comum;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria_historico", schema = "apoio")
public class AuditoriaHistorico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String entidade;

    @Column(name = "registro_id", nullable = false)
    private Long registroId;

    @Column(nullable = false, length = 30)
    private String operacao;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "autor_usuario_id")
    private Long autorUsuarioId;

    @Column(name = "ocorrido_em", nullable = false)
    private LocalDateTime ocorridoEm;

    protected AuditoriaHistorico() {
    }

    public AuditoriaHistorico(
            String entidade,
            Long registroId,
            String operacao,
            String descricao,
            Long autorUsuarioId
    ) {
        this.entidade = entidade;
        this.registroId = registroId;
        this.operacao = operacao;
        this.descricao = descricao;
        this.autorUsuarioId = autorUsuarioId;
        this.ocorridoEm = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getEntidade() {
        return entidade;
    }

    public Long getRegistroId() {
        return registroId;
    }

    public String getOperacao() {
        return operacao;
    }

    public String getDescricao() {
        return descricao;
    }

    public Long getAutorUsuarioId() {
        return autorUsuarioId;
    }

    public LocalDateTime getOcorridoEm() {
        return ocorridoEm;
    }
}
