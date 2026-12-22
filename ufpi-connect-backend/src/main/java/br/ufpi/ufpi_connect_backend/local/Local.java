package br.ufpi.ufpi_connect_backend.local;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "locais")
public class Local {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoLocal tipo;

    @Column(nullable = false, length = 60)
    private String bloco;

    @Column(length = 20)
    private String andar;

    @Column(columnDefinition = "text")
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusLocal status = StatusLocal.ATIVO;

    protected Local() {
    }

    public Local(String nome, TipoLocal tipo, String bloco, String andar) {
        this.nome = nome;
        this.tipo = tipo;
        this.bloco = bloco;
        this.andar = andar;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public TipoLocal getTipo() {
        return tipo;
    }

    public String getBloco() {
        return bloco;
    }

    public String getAndar() {
        return andar;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public StatusLocal getStatus() {
        return status;
    }

    public void setStatus(StatusLocal status) {
        this.status = status;
    }

    public boolean isAtivo() {
        return status == StatusLocal.ATIVO;
    }
}
