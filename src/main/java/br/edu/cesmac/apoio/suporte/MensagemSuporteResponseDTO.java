package br.edu.cesmac.apoio.suporte;

import java.time.LocalDateTime;

public record MensagemSuporteResponseDTO(
        Long id,
        Long chamadoId,
        Long autorUsuarioId,
        String autorPerfil,
        String mensagem,
        boolean possuiAnexo,
        String anexoUrl,
        LocalDateTime criadoEm
) {
    public static MensagemSuporteResponseDTO fromEntity(MensagemSuporte m) {
        boolean temAnexo = m.getFicheiroAnexoPath() != null && !m.getFicheiroAnexoPath().isBlank();
        return new MensagemSuporteResponseDTO(
                m.getId(),
                m.getChamado().getId(),
                m.getAutorUsuario().getId(),
                m.getAutorUsuario().getPerfil().name(),
                m.getMensagem(),
                temAnexo,
                temAnexo ? "/arquivos/suporte/mensagens/" + m.getId() + "/anexo" : null,
                m.getCriadoEm()
        );
    }
}
