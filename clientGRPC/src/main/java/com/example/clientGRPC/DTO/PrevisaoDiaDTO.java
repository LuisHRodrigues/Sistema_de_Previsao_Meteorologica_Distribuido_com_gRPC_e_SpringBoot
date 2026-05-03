package com.example.clientGRPC.DTO;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class PrevisaoDiaDTO {

    public String dia;
    public BigDecimal temperatura;

    public void setTemperatura(double valor) {
        this.temperatura = BigDecimal
                .valueOf(valor)
                .setScale(1, RoundingMode.HALF_UP);
    }
}
