package br.ufpi.ufpi_connect_backend;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

/** Relógio de teste cujo instante é definido explicitamente. */
public class RelogioControlado extends Clock {

    private volatile Instant agora;

    public RelogioControlado(Instant agora) {
        this.agora = agora;
    }

    public void ajustar(Instant agora) {
        this.agora = agora;
    }

    @Override
    public Instant instant() {
        return agora;
    }

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }
}
