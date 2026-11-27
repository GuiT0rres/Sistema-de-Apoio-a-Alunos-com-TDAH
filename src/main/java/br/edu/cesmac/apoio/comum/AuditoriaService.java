package br.edu.cesmac.apoio.comum;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditoriaService {

    private final AuditoriaHistoricoRepository auditoriaRepository;

    public AuditoriaService(AuditoriaHistoricoRepository auditoriaRepository) {
        this.auditoriaRepository = auditoriaRepository;
    }

    @Transactional
    public void registrar(String entidade, Long registroId, String operacao, String descricao, Long autorUsuarioId) {
        AuditoriaHistorico registro = new AuditoriaHistorico(entidade, registroId, operacao, descricao, autorUsuarioId);
        auditoriaRepository.save(registro);
    }

    @Transactional(readOnly = true)
    public List<AuditoriaHistorico> listarPorEntidadeERegistro(String entidade, Long registroId) {
        return auditoriaRepository.findByEntidadeAndRegistroIdOrderByOcorridoEmDesc(entidade, registroId);
    }
}
