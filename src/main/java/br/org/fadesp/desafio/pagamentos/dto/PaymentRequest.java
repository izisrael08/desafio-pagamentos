package br.org.fadesp.desafio.pagamentos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import java.math.BigDecimal;
import br.org.fadesp.desafio.pagamentos.model.PaymentMethod;
import jakarta.validation.constraints.AssertTrue;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Data
public class PaymentRequest {
    @NotNull(message = "O código do débito é obrigatório")
    private Integer debitoCodigo;

    @NotBlank(message = "O documento do pagador (CPF/CNPJ) é obrigatório")
    private String pagadorDocumento;

    @NotNull(message = "O método de pagamento é obrigatório")
    private PaymentMethod metodoPagamento;

    private String cartaoNumero;

    @NotNull(message = "O valor é obrigatório")
    @Positive(message = "O valor deve ser positivo")
    private BigDecimal valor;

    @JsonIgnore
    @AssertTrue(message = "Número do cartão é obrigatório para crédito/débito e não deve ser informado para Pix/Boleto.")
    public boolean isValidPayment() {
        if (metodoPagamento == null) return true;

        boolean isCartao = metodoPagamento == PaymentMethod.CARTAO_CREDITO ||
                metodoPagamento == PaymentMethod.CARTAO_DEBITO;

        if (isCartao) {
            return cartaoNumero != null && !cartaoNumero.isBlank();
        } else {
            return cartaoNumero == null || cartaoNumero.isBlank();
        }
    }
}