package br.org.fadesp.desafio.pagamentos.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum PaymentMethod {
    @JsonProperty("boleto")
    BOLETO,

    @JsonProperty("pix")
    PIX,

    @JsonProperty("cartao_credito")
    CARTAO_CREDITO,

    @JsonProperty("cartao_debito")
    CARTAO_DEBITO
}