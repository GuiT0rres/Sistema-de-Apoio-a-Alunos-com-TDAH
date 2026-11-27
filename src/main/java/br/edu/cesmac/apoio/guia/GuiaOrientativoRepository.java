package br.edu.cesmac.apoio.guia;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GuiaOrientativoRepository extends JpaRepository<GuiaOrientativo, Long> {

    List<GuiaOrientativo> findByStatusPublicacaoOrderByAtualizadoEmDesc(Short statusPublicacao);
}
