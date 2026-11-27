package br.edu.cesmac.apoio.comum;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditoriaHistoricoRepository extends JpaRepository<AuditoriaHistorico, Long> {

    List<AuditoriaHistorico> findByEntidadeAndRegistroIdOrderByOcorridoEmDesc(String entidade, Long registroId);
}
