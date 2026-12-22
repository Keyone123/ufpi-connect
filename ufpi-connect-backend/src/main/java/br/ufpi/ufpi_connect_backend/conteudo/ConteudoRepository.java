package br.ufpi.ufpi_connect_backend.conteudo;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ConteudoRepository extends JpaRepository<Conteudo, Long> {

    /**
     * Conteúdos de um local com a visibilidade e o status pedidos, vigentes em {@code agora}.
     * Um único instante é usado nos dois limites: início inclusivo, fim exclusivo.
     */
    @Query("""
            select new br.ufpi.ufpi_connect_backend.conteudo.ConteudoPublicoResponse(
                c.id, c.titulo, c.descricao, c.categoria, c.inicioPublicacao, c.fimPublicacao)
            from Conteudo c join c.locais l
            where l.id = :localId
              and c.visibilidade = :visibilidade
              and c.status = :status
              and c.inicioPublicacao <= :agora
              and c.fimPublicacao > :agora
            order by c.inicioPublicacao desc, c.id desc
            """)
    List<ConteudoPublicoResponse> buscarVigentesPorLocal(
            @Param("localId") Long localId,
            @Param("visibilidade") VisibilidadeConteudo visibilidade,
            @Param("status") StatusConteudo status,
            @Param("agora") Instant agora);
}
