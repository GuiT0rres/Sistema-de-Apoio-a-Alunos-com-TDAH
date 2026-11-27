package br.edu.cesmac.apoio.notificacao;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificacaoRepository extends JpaRepository<Notificacao, Long> {

    List<Notificacao> findByDestinatarioUsuarioIdAndOcultadaFalseOrderByEnviadoEmDesc(Long destinatarioUsuarioId);

    List<Notificacao> findByDestinatarioUsuarioIdAndStatusLeituraTrueAndOcultadaFalse(Long destinatarioUsuarioId);
}
