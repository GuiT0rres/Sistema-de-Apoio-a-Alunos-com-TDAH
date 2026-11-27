package br.edu.cesmac.apoio.cadastro;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlunoRepository extends JpaRepository<Aluno, Long> {

    boolean existsByResponsavelIdAndStatus(Long responsavelId, Short status);

    List<Aluno> findByResponsavelId(Long responsavelId);

    Optional<Aluno> findByUsuarioId(Long usuarioId);
}
