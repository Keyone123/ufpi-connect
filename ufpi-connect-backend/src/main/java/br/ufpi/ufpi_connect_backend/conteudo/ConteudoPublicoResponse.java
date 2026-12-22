package br.ufpi.ufpi_connect_backend.conteudo;

import java.time.Instant;

/** Conteúdo exposto na consulta pública por local. */
public record ConteudoPublicoResponse(
        Long id,
        String titulo,
        String descricao,
        CategoriaConteudo categoria,
        Instant inicioPublicacao,
        Instant fimPublicacao) {
}
