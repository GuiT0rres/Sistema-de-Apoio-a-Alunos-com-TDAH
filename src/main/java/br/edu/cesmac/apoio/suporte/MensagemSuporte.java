package br.edu.cesmac.apoio.suporte;

import br.edu.cesmac.apoio.autenticacao.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "mensagem_suporte", schema = "apoio")
public class MensagemSuporte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chamado_id", nullable = false)
    private ChamadoSuporte chamado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "autor_usuario_id", nullable = false)
    private Usuario autorUsuario;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String mensagem;

    @Column(name = "ficheiro_anexo_path", length = 255)
    private String ficheiroAnexoPath;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    protected MensagemSuporte() {
    }

    public MensagemSuporte(
            ChamadoSuporte chamado,
            Usuario autorUsuario,
            String mensagem,
            String ficheiroAnexoPath
    ) {
        this.chamado = chamado;
        this.autorUsuario = autorUsuario;
        this.mensagem = mensagem;
        this.ficheiroAnexoPath = ficheiroAnexoPath;
    }

    @PrePersist
    void prePersist() {
        this.criadoEm = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public ChamadoSuporte getChamado() {
        return chamado;
    }

    public Usuario getAutorUsuario() {
        return autorUsuario;
    }

    public String getMensagem() {
        return mensagem;
    }

    public String getFicheiroAnexoPath() {
        return ficheiroAnexoPath;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }
}
