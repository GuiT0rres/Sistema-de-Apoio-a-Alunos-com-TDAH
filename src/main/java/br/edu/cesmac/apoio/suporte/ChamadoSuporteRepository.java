package br.edu.cesmac.apoio.suporte;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChamadoSuporteRepository extends JpaRepository<ChamadoSuporte, Long> {

    List<ChamadoSuporte> findByRemetenteUsuarioIdOrderByAtualizadoEmDesc(Long remetenteUsuarioId);

    List<ChamadoSuporte> findByAlunoIdInOrderByAtualizadoEmDesc(List<Long> alunoIds);

    List<ChamadoSuporte> findAllByOrderByAtualizadoEmDesc();
}
