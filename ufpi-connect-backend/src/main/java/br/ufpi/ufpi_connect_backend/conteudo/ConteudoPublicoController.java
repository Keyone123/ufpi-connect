package br.ufpi.ufpi_connect_backend.conteudo;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Consulta pública (sem autenticação) dos conteúdos de um local. */
@RestController
@RequestMapping("/api/locais")
public class ConteudoPublicoController {

    private final ConsultaConteudoService consultaConteudoService;

    public ConteudoPublicoController(ConsultaConteudoService consultaConteudoService) {
        this.consultaConteudoService = consultaConteudoService;
    }

    @GetMapping("/{localId}/conteudos")
    public List<ConteudoPublicoResponse> listarConteudos(@PathVariable Long localId) {
        return consultaConteudoService.listarPublicosVigentes(localId);
    }
}
