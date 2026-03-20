package br.org.fadesp.desafio.pagamentos.service;

import br.org.fadesp.desafio.pagamentos.dto.PaymentRequest;
import br.org.fadesp.desafio.pagamentos.model.Payment;
import br.org.fadesp.desafio.pagamentos.model.PaymentStatus;
import br.org.fadesp.desafio.pagamentos.repository.PaymentRepository;
import br.org.fadesp.desafio.pagamentos.specification.PaymentSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository repository;

    // Requisito 1: Receber pagamento
    public Payment save(Payment payment) {
        return repository.save(payment);
    }

    // Requisito 2: Atualizar Status com validação
    @Transactional
    public Payment updateStatus(Long id, PaymentStatus newStatus) {
        Payment payment = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pagamento não encontrado"));

        // Chama a lógica que criamos no Enum
        if (!payment.getStatus().isValidTransition(newStatus)) {
            throw new RuntimeException("Transição de status inválida de "
                    + payment.getStatus() + " para " + newStatus);
        }

        payment.setStatus(newStatus);
        return repository.save(payment);
    }

    // Requisito 3: Listar e Filtrar com consulta dinâmica
    public List<Payment> listAll(Integer debito, String documento, PaymentStatus status) {
        Specification<Payment> spec = Specification.where(
                PaymentSpecification.debitoCodigoEquals(debito)
        ).and(
                PaymentSpecification.pagadorDocumentoEquals(documento)
        ).and(
                PaymentSpecification.statusEquals(status)
        );
        return repository.findAll(spec);
    }

    // Requisito 4: Exclusão Lógica
    @Transactional
    public void softDelete(Long id) {
        Payment payment = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pagamento não encontrado"));

        if (payment.getStatus() != PaymentStatus.PENDENTE) {
            throw new RuntimeException("Apenas pagamentos PENDENTES podem ser excluídos.");
        }

        payment.setStatus(PaymentStatus.INATIVO);
        repository.save(payment);
    }

    public Payment createFromRequest(PaymentRequest request) {
        return Payment.builder()
                .debitoCodigo(request.getDebitoCodigo())
                .pagadorDocumento(request.getPagadorDocumento())
                .metodoPagamento(request.getMetodoPagamento())
                .cartaoNumero(request.getCartaoNumero())
                .valor(request.getValor())
                .status(PaymentStatus.PENDENTE)
                .build();
    }
}
