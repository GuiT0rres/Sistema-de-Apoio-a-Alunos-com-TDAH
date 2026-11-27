package br.edu.cesmac.apoio.assistiva;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PreferenciaAssistivaRepository extends JpaRepository<PreferenciaAssistiva, Long> {

    Optional<PreferenciaAssistiva> findByAlunoId(Long alunoId);
}
