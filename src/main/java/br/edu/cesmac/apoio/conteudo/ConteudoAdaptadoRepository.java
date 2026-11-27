package br.edu.cesmac.apoio.conteudo;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConteudoAdaptadoRepository extends JpaRepository<ConteudoAdaptado, Long> {

    List<ConteudoAdaptado> findByStatusOrderByAtualizadoEmDesc(Short status);

    List<ConteudoAdaptado> findAllByOrderByAtualizadoEmDesc();
}
