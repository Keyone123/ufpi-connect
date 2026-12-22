package br.ufpi.ufpi_connect_backend.conteudo;

public enum VisibilidadeConteudo {
    /** Qualquer pessoa, inclusive visitantes. */
    PUBLICO,
    /** Exige login institucional. */
    COMUNIDADE_ACADEMICA,
    /** Exige permissão ou vínculo específico. */
    SEGMENTADO
}
