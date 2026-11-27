package br.edu.cesmac.apoio.validacao;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ValidacaoDocumentalRepository extends JpaRepository<ValidacaoDocumental, Long> {

    Optional<ValidacaoDocumental> findByAlunoId(Long alunoId);

    List<ValidacaoDocumental> findAllByOrderByDataSubmissaoAsc();
}
