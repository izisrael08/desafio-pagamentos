package br.org.fadesp.desafio.pagamentos.specification;

import br.org.fadesp.desafio.pagamentos.model.Payment;
import br.org.fadesp.desafio.pagamentos.model.PaymentStatus;
import org.springframework.data.jpa.domain.Specification;

public final class PaymentSpecification {

    // Evita que a classe seja instanciada
    private PaymentSpecification() {}

    public static Specification<Payment> debitoCodigoEquals(Integer debitoCodigo) {
        return (root, query, criteriaBuilder) ->
                debitoCodigo == null ? null : criteriaBuilder.equal(root.get("debitoCodigo"), debitoCodigo);
    }

    public static Specification<Payment> pagadorDocumentoEquals(String pagadorDocumento) {
        return (root, query, criteriaBuilder) ->
                pagadorDocumento == null || pagadorDocumento.isBlank() ? null : criteriaBuilder.equal(root.get("pagadorDocumento"), pagadorDocumento);
    }

    public static Specification<Payment> statusEquals(PaymentStatus status) {
        return (root, query, criteriaBuilder) ->
                status == null ? null : criteriaBuilder.equal(root.get("status"), status);
    }
}
