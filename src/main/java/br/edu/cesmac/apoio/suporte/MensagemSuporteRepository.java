package br.edu.cesmac.apoio.suporte;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MensagemSuporteRepository extends JpaRepository<MensagemSuporte, Long> {

    List<MensagemSuporte> findByChamadoIdOrderByCriadoEmAsc(Long chamadoId);
}
