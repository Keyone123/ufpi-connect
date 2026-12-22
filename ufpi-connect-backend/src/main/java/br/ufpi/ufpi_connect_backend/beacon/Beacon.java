package br.ufpi.ufpi_connect_backend.beacon;

import br.ufpi.ufpi_connect_backend.local.Local;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Transmissor BLE. Anuncia apenas um identificador lógico; a associação ao local
 * (e, por meio dele, ao conteúdo) fica somente no backend.
 */
@Entity
@Table(name = "beacons")
public class Beacon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "identificador_ble", nullable = false, unique = true, length = 64)
    private String identificadorBle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "local_id", nullable = false)
    private Local local;

    /** Potência de transmissão em dBm. */
    @Column(name = "potencia_tx")
    private Integer potenciaTx;

    @Column(name = "intervalo_anuncio_ms")
    private Integer intervaloAnuncioMs;

    @Column(nullable = false)
    private boolean ativo = true;

    protected Beacon() {
    }

    public Beacon(String identificadorBle, Local local) {
        this.identificadorBle = identificadorBle;
        this.local = local;
    }

    public Long getId() {
        return id;
    }

    public String getIdentificadorBle() {
        return identificadorBle;
    }

    public Local getLocal() {
        return local;
    }

    public Integer getPotenciaTx() {
        return potenciaTx;
    }

    public void setPotenciaTx(Integer potenciaTx) {
        this.potenciaTx = potenciaTx;
    }

    public Integer getIntervaloAnuncioMs() {
        return intervaloAnuncioMs;
    }

    public void setIntervaloAnuncioMs(Integer intervaloAnuncioMs) {
        this.intervaloAnuncioMs = intervaloAnuncioMs;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
}
