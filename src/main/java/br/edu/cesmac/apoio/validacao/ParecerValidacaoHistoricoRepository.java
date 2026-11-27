package br.edu.cesmac.apoio.validacao;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParecerValidacaoHistoricoRepository extends JpaRepository<ParecerValidacaoHistorico, Long> {

    List<ParecerValidacaoHistorico> findByValidacaoIdOrderByCriadoEmDesc(Long validacaoId);
}
