package br.edu.cesmac.apoio.notificacao;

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
@Table(name = "notificacao", schema = "apoio")
public class Notificacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destinatario_usuario_id", nullable = false)
    private Usuario destinatarioUsuario;

    @Column(nullable = false)
    private Short categoria; // 1:Novo Conteúdo, 2:Resposta de Suporte, 3:Lembrete de Agendamento

    @Column(nullable = false, length = 140)
    private String titulo;

    @Column(name = "mensagem_curta", nullable = false, length = 280)
    private String mensagemCurta;

    @Column(name = "status_leitura", nullable = false)
    private boolean statusLeitura;

    @Column(nullable = false)
    private boolean ocultada;

    @Column(name = "enviado_em", nullable = false)
    private LocalDateTime enviadoEm;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    protected Notificacao() {
    }

    public Notificacao(Usuario destinatarioUsuario, Short categoria, String titulo, String mensagemCurta) {
        this.destinatarioUsuario = destinatarioUsuario;
        this.categoria = categoria;
        this.titulo = titulo;
        this.mensagemCurta = mensagemCurta;
    }

    @PrePersist
    void prePersist() {
        LocalDateTime agora = LocalDateTime.now();
        this.criadoEm = agora;
        if (this.enviadoEm == null) {
            this.enviadoEm = agora;
        }
    }

    public Long getId() {
        return id;
    }

    public Usuario getDestinatarioUsuario() {
        return destinatarioUsuario;
    }

    public Short getCategoria() {
        return categoria;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getMensagemCurta() {
        return mensagemCurta;
    }

    public boolean isStatusLeitura() {
        return statusLeitura;
    }

    public void setStatusLeitura(boolean statusLeitura) {
        this.statusLeitura = statusLeitura;
    }

    public boolean isOcultada() {
        return ocultada;
    }

    public void setOcultada(boolean ocultada) {
        this.ocultada = ocultada;
    }

    public LocalDateTime getEnviadoEm() {
        return enviadoEm;
    }
}
