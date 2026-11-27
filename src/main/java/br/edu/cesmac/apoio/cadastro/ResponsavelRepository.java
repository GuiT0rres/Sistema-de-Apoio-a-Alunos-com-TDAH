package br.edu.cesmac.apoio.cadastro;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResponsavelRepository extends JpaRepository<Responsavel, Long> {

    boolean existsByCpf(String cpf);

    Optional<Responsavel> findByUsuarioId(Long usuarioId);
}
