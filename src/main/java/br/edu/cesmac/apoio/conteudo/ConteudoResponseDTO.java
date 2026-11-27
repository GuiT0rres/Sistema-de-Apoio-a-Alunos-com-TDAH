package br.edu.cesmac.apoio.conteudo;

import java.time.LocalDateTime;

public record ConteudoResponseDTO(
        Long id,
        String titulo,
        Short tipoMidia,
        String tipoMidiaRotulo,
        Short focoConteudo,
        String focoConteudoRotulo,
        String recursoReproducao,
        String componenteAssistivoVinculado,
        Short status,
        String statusRotulo,
        LocalDateTime atualizadoEm
) {
    public static ConteudoResponseDTO fromEntity(ConteudoAdaptado c) {
        String tipoRotulo = switch (c.getTipoMidia()) {
            case 1 -> "Vídeo";
            case 2 -> "PDF";
            case 3 -> "Jogo Educativo";
            default -> "Material";
        };
        String focoRotulo = switch (c.getFocoConteudo()) {
            case 1 -> "TDAH";
            case 2 -> "Discalculia";
            case 3 -> "Geral";
            default -> "Geral";
        };
        String statusRotulo = c.getStatus() == 1 ? "Ativo" : "Inativo";
        return new ConteudoResponseDTO(
                c.getId(),
                c.getTitulo(),
                c.getTipoMidia(),
                tipoRotulo,
                c.getFocoConteudo(),
                focoRotulo,
                c.getRecursoReproducao(),
                c.getComponenteAssistivoVinculado(),
                c.getStatus(),
                statusRotulo,
                c.getAtualizadoEm()
        );
    }
}
