package br.ufpi.ufpi_connect_backend.conteudo;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

import br.ufpi.ufpi_connect_backend.local.Local;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

/**
 * Publicação associada a um ou mais locais. A vigência é o intervalo
 * [inicioPublicacao, fimPublicacao): início inclusivo, fim exclusivo.
 */
@Entity
@Table(name = "conteudos")
public class Conteudo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(nullable = false, columnDefinition = "text")
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CategoriaConteudo categoria;

    @Column(name = "inicio_publicacao", nullable = false)
    private Instant inicioPublicacao;

    @Column(name = "fim_publicacao", nullable = false)
    private Instant fimPublicacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private VisibilidadeConteudo visibilidade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusConteudo status = StatusConteudo.RASCUNHO;

    @ManyToMany
    @JoinTable(
            name = "conteudo_local",
            joinColumns = @JoinColumn(name = "conteudo_id"),
            inverseJoinColumns = @JoinColumn(name = "local_id"))
    private Set<Local> locais = new HashSet<>();

    protected Conteudo() {
    }

    public Conteudo(String titulo, String descricao, CategoriaConteudo categoria,
            Instant inicioPublicacao, Instant fimPublicacao, VisibilidadeConteudo visibilidade) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.categoria = categoria;
        this.inicioPublicacao = inicioPublicacao;
        this.fimPublicacao = fimPublicacao;
        this.visibilidade = visibilidade;
    }

    public void vincularLocal(Local local) {
        locais.add(local);
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public CategoriaConteudo getCategoria() {
        return categoria;
    }

    public Instant getInicioPublicacao() {
        return inicioPublicacao;
    }

    public Instant getFimPublicacao() {
        return fimPublicacao;
    }

    public VisibilidadeConteudo getVisibilidade() {
        return visibilidade;
    }

    public StatusConteudo getStatus() {
        return status;
    }

    public void setStatus(StatusConteudo status) {
        this.status = status;
    }

    public Set<Local> getLocais() {
        return locais;
    }
}
