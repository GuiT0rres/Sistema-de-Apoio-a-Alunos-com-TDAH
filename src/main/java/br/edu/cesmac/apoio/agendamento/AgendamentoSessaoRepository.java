package br.edu.cesmac.apoio.agendamento;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgendamentoSessaoRepository extends JpaRepository<AgendamentoSessao, Long> {

    List<AgendamentoSessao> findByProfissionalIdOrderByDataHoraSessaoAsc(Long profissionalId);

    List<AgendamentoSessao> findByAlunoIdInOrderByDataHoraSessaoAsc(List<Long> alunoIds);

    List<AgendamentoSessao> findBySolicitanteUsuarioIdOrderByDataHoraSessaoAsc(Long solicitanteUsuarioId);

    List<AgendamentoSessao> findAllByOrderByDataHoraSessaoAsc();
}
