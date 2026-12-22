package br.ufpi.ufpi_connect_backend.conteudo;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import br.ufpi.ufpi_connect_backend.RelogioControlado;
import br.ufpi.ufpi_connect_backend.local.Local;
import br.ufpi.ufpi_connect_backend.local.LocalRepository;
import br.ufpi.ufpi_connect_backend.local.StatusLocal;
import br.ufpi.ufpi_connect_backend.local.TipoLocal;

/**
 * Critérios de aceite da etapa 1 contra o PostgreSQL migrado pelo Flyway.
 * Cada teste roda numa transação desfeita ao final: os dados de teste não ficam no banco.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ConsultaConteudoPublicoTests {

    /** Instante de referência dos cenários. */
    static final Instant T = Instant.parse("2026-03-10T12:00:00Z");

    @TestConfiguration
    static class RelogioTesteConfig {
        @Bean
        @Primary
        RelogioControlado relogioControlado() {
            return new RelogioControlado(T);
        }
    }

    @Autowired
    MockMvc mockMvc;

    @Autowired
    RelogioControlado relogio;

    @Autowired
    LocalRepository localRepository;

    @Autowired
    ConteudoRepository conteudoRepository;

    Local salaA;
    Local salaB;
    Local salaSemVigentes;
    Local salaInativa;
    Conteudo exclusivoA;

    @BeforeEach
    void prepararDados() {
        relogio.ajustar(T);

        salaA = localRepository.save(new Local("Teste Sala A", TipoLocal.SALA, "Bloco Teste", "1"));
        salaB = localRepository.save(new Local("Teste Sala B", TipoLocal.SALA, "Bloco Teste", "1"));
        salaSemVigentes = localRepository.save(new Local("Teste Sala C", TipoLocal.SALA, "Bloco Teste", "2"));
        Local inativa = new Local("Teste Sala Inativa", TipoLocal.SALA, "Bloco Teste", "2");
        inativa.setStatus(StatusLocal.INATIVO);
        salaInativa = localRepository.save(inativa);

        exclusivoA = aviso("Exclusivo A", T.minus(dias(1)), T.plus(dias(1)), salaA);
        aviso("Compartilhado A e B", T.minus(horas(2)), T.plus(dias(3)), salaA, salaB);
        aviso("Inicia em T", T, T.plus(dias(1)), salaA);
        aviso("Termina em T", T.minus(dias(3)), T, salaA);
        aviso("Futuro", T.plus(horas(1)), T.plus(dias(2)), salaA);
        aviso("Vencido", T.minus(dias(2)), T.minus(horas(1)), salaA, salaSemVigentes);
        aviso("Retirado", T.minus(dias(1)), T.plus(dias(1)), StatusConteudo.RETIRADO,
                VisibilidadeConteudo.PUBLICO, salaA, salaSemVigentes);
        aviso("Rascunho", T.minus(dias(1)), T.plus(dias(1)), StatusConteudo.RASCUNHO,
                VisibilidadeConteudo.PUBLICO, salaA);
        aviso("Restrito", T.minus(dias(1)), T.plus(dias(1)), StatusConteudo.PUBLICADO,
                VisibilidadeConteudo.COMUNIDADE_ACADEMICA, salaA, salaSemVigentes);
        aviso("Segmentado", T.minus(dias(1)), T.plus(dias(1)), StatusConteudo.PUBLICADO,
                VisibilidadeConteudo.SEGMENTADO, salaA);
        aviso("Vigente em sala inativa", T.minus(dias(1)), T.plus(dias(1)), salaInativa);
    }

    @Test
    void salaARetornaApenasAvisosPublicosPublicadosEVigentes() throws Exception {
        consultar(salaA)
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[*].titulo", contains("Inicia em T", "Compartilhado A e B", "Exclusivo A")));
    }

    @Test
    void salaBRecebeOAvisoCompartilhadoMasNaoOExclusivoDeA() throws Exception {
        consultar(salaB)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].titulo").value("Compartilhado A e B"));
    }

    @Test
    void inicioInclusivoEFimExclusivo() throws Exception {
        // Um segundo antes de T: "Inicia em T" ainda não começou e "Termina em T" ainda vale.
        relogio.ajustar(T.minusSeconds(1));
        consultar(salaA)
                .andExpect(jsonPath("$[*].titulo", contains("Compartilhado A e B", "Exclusivo A", "Termina em T")));

        // Exatamente em T: o início é inclusivo e o fim é exclusivo.
        relogio.ajustar(T);
        consultar(salaA)
                .andExpect(jsonPath("$[*].titulo", contains("Inicia em T", "Compartilhado A e B", "Exclusivo A")));
    }

    @Test
    void avisoFuturoApareceNoInstanteDoSeuInicio() throws Exception {
        relogio.ajustar(T.plus(horas(1)).minusSeconds(1));
        consultar(salaA)
                .andExpect(jsonPath("$[*].titulo", contains("Inicia em T", "Compartilhado A e B", "Exclusivo A")));

        relogio.ajustar(T.plus(horas(1)));
        consultar(salaA)
                .andExpect(jsonPath("$[*].titulo",
                        contains("Futuro", "Inicia em T", "Compartilhado A e B", "Exclusivo A")));
    }

    @Test
    void avisoRetiradoSaiDaConsultaSeguinte() throws Exception {
        consultar(salaA).andExpect(jsonPath("$", hasSize(3)));

        exclusivoA.setStatus(StatusConteudo.RETIRADO);
        conteudoRepository.saveAndFlush(exclusivoA);

        consultar(salaA)
                .andExpect(jsonPath("$[*].titulo", contains("Inicia em T", "Compartilhado A e B")));
    }

    @Test
    void salaCadastradaSemAvisosVigentesRetornaListaVazia() throws Exception {
        // A sala tem avisos vencido, retirado e restrito, mas nenhum vigente público.
        consultar(salaSemVigentes)
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void respostaExpoeOsCamposPublicosEInstantesEmIso8601() throws Exception {
        consultar(salaB)
                .andExpect(jsonPath("$[0].id").isNumber())
                .andExpect(jsonPath("$[0].descricao").value("Descrição de Compartilhado A e B"))
                .andExpect(jsonPath("$[0].categoria").value("AVISO"))
                .andExpect(jsonPath("$[0].inicioPublicacao").value("2026-03-10T10:00:00Z"))
                .andExpect(jsonPath("$[0].fimPublicacao").value("2026-03-13T12:00:00Z"))
                .andExpect(jsonPath("$[0].visibilidade").doesNotExist())
                .andExpect(jsonPath("$[0].status").doesNotExist());
    }

    @Test
    void localInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/api/locais/{id}/conteudos", Long.MAX_VALUE))
                .andExpect(status().isNotFound());
    }

    @Test
    void localInativoRetorna404() throws Exception {
        consultar(salaInativa).andExpect(status().isNotFound());
    }

    private ResultActions consultar(Local local) throws Exception {
        return mockMvc.perform(get("/api/locais/{id}/conteudos", local.getId()));
    }

    private Conteudo aviso(String titulo, Instant inicio, Instant fim, Local... locais) {
        return aviso(titulo, inicio, fim, StatusConteudo.PUBLICADO, VisibilidadeConteudo.PUBLICO, locais);
    }

    private Conteudo aviso(String titulo, Instant inicio, Instant fim, StatusConteudo status,
            VisibilidadeConteudo visibilidade, Local... locais) {
        Conteudo conteudo = new Conteudo(titulo, "Descrição de " + titulo, CategoriaConteudo.AVISO,
                inicio, fim, visibilidade);
        conteudo.setStatus(status);
        for (Local local : locais) {
            conteudo.vincularLocal(local);
        }
        return conteudoRepository.save(conteudo);
    }

    private static Duration dias(long n) {
        return Duration.ofDays(n);
    }

    private static Duration horas(long n) {
        return Duration.ofHours(n);
    }
}
