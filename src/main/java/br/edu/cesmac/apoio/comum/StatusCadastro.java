package br.edu.cesmac.apoio.comum;

public enum StatusCadastro {
    PENDENTE_APROVACAO((short) 1, "Pendente de Aprovação"),
    ATIVO((short) 2, "Ativo"),
    SUSPENSO((short) 3, "Suspenso"),
    CANCELADO((short) 4, "Cancelado");

    private final short codigo;
    private final String descricao;

    StatusCadastro(short codigo, String descricao) {
        this.codigo = codigo;
        this.descricao = descricao;
    }

    public short getCodigo() {
        return codigo;
    }

    public String getDescricao() {
        return descricao;
    }

    public static StatusCadastro porCodigo(Short codigo) {
        if (codigo == null) {
            throw new RegraNegocioException("Status cadastral obrigatório.");
        }
        for (StatusCadastro status : values()) {
            if (status.codigo == codigo) {
                return status;
            }
        }
        throw new RegraNegocioException("Status cadastral inválido.");
    }
}
