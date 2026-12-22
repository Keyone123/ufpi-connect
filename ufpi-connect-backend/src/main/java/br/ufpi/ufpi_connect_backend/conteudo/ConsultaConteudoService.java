package br.ufpi.ufpi_connect_backend.conteudo;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.ufpi.ufpi_connect_backend.local.Local;
import br.ufpi.ufpi_connect_backend.local.LocalRepository;

@Service
public class ConsultaConteudoService {

    private final LocalRepository localRepository;
    private final ConteudoRepository conteudoRepository;
    private final Clock relogio;

    public ConsultaConteudoService(LocalRepository localRepository, ConteudoRepository conteudoRepository,
            Clock relogio) {
        this.localRepository = localRepository;
        this.conteudoRepository = conteudoRepository;
        this.relogio = relogio;
    }

    /**
     * Conteúdos públicos, publicados e vigentes de um local ativo. O instante é lido
     * uma única vez e vale para toda a consulta.
     *
     * @throws ResponseStatusException 404 se o local não existe ou está inativo
     */
    @Transactional(readOnly = true)
    public List<ConteudoPublicoResponse> listarPublicosVigentes(Long localId) {
        Instant agora = relogio.instant();
        localRepository.findById(localId)
                .filter(Local::isAtivo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Local não encontrado"));
        return conteudoRepository.buscarVigentesPorLocal(
                localId, VisibilidadeConteudo.PUBLICO, StatusConteudo.PUBLICADO, agora);
    }
}
