package br.edu.cesmac.apoio.cadastro;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfissionalRepository extends JpaRepository<Profissional, Long> {

    boolean existsByCpf(String cpf);

    boolean existsByRegistroProfissionalIgnoreCase(String registroProfissional);

    Optional<Profissional> findByUsuarioId(Long usuarioId);

    List<Profissional> findByStatusOrderByNomeCompletoAsc(Short status);
}
