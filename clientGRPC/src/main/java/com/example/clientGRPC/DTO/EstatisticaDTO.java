package com.example.clientGRPC.DTO;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class EstatisticaDTO {

    public String cidade;
    public BigDecimal media;
    public BigDecimal minima;
    public BigDecimal maxima;

    public void setMedia(double valor) {
        this.media = BigDecimal
                .valueOf(valor)
                .setScale(1, RoundingMode.HALF_UP);
    }

    public void setMinima(double valor) {
        this.minima = BigDecimal
                .valueOf(valor)
                .setScale(1, RoundingMode.HALF_UP);
    }

    public void setMaxima(double valor) {
        this.maxima = BigDecimal
                .valueOf(valor)
                .setScale(1, RoundingMode.HALF_UP);
    }
}