package br.org.fadesp.desafio.pagamentos.service;

import br.org.fadesp.desafio.pagamentos.model.Payment;
import br.org.fadesp.desafio.pagamentos.model.PaymentStatus;
import br.org.fadesp.desafio.pagamentos.repository.PaymentRepository;
import br.org.fadesp.desafio.pagamentos.model.PaymentMethod;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository repository;

    @InjectMocks
    private PaymentService service;

    @Test
    @DisplayName("Deve salvar um novo pagamento com sucesso")
    void shouldSavePayment() {
        Payment payment = Payment.builder()
                .debitoCodigo(101)
                .metodoPagamento(PaymentMethod.PIX)
                .build();

        when(repository.save(any())).thenReturn(payment);

        Payment saved = service.save(payment);

        assertNotNull(saved);
        assertEquals(PaymentMethod.PIX, saved.getMetodoPagamento());
        verify(repository, times(1)).save(payment);
    }

    @Test
    @DisplayName("Deve permitir transição de Pendente para Processado com Sucesso")
    void shouldUpdateStatusFromPendingToSuccess() {
        Payment payment = Payment.builder().id(1L).status(PaymentStatus.PENDENTE).build();
        when(repository.findById(1L)).thenReturn(Optional.of(payment));
        when(repository.save(any())).thenReturn(payment);

        Payment updated = service.updateStatus(1L, PaymentStatus.PROCESSADO_SUCESSO);

        assertEquals(PaymentStatus.PROCESSADO_SUCESSO, updated.getStatus());
    }

    @Test
    @DisplayName("Erro: Não deve permitir alterar status de pagamento já finalizado")
    void shouldThrowExceptionWhenUpdateStatusFromSuccess() {
        Payment payment = Payment.builder().id(1L).status(PaymentStatus.PROCESSADO_SUCESSO).build();
        when(repository.findById(1L)).thenReturn(Optional.of(payment));

        assertThrows(RuntimeException.class, () ->
                service.updateStatus(1L, PaymentStatus.PROCESSADO_FALHA));
    }

    @Test
    @DisplayName("Erro: Deve lançar exceção ao buscar ID inexistente")
    void shouldThrowExceptionWhenIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.updateStatus(99L, PaymentStatus.PROCESSADO_SUCESSO));
    }

    @Test
    @DisplayName("Deve realizar exclusão lógica (Inativo) apenas se for Pendente")
    void shouldSoftDeleteOnlyIfPending() {
        Payment pending = Payment.builder().id(1L).status(PaymentStatus.PENDENTE).build();
        when(repository.findById(1L)).thenReturn(Optional.of(pending));

        service.softDelete(1L);

        assertEquals(PaymentStatus.INATIVO, pending.getStatus());
        verify(repository).save(pending);
    }

    @Test
    @DisplayName("Erro: Não deve permitir exclusão de pagamento já processado")
    void shouldNotDeleteProcessedPayment() {
        Payment processed = Payment.builder().id(1L).status(PaymentStatus.PROCESSADO_SUCESSO).build();
        when(repository.findById(1L)).thenReturn(Optional.of(processed));

        assertThrows(RuntimeException.class, () -> service.softDelete(1L));
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Deve listar por Documento quando o filtro for informado")
    void shouldListByDocument() {
        String doc = "12345678901";
        when(repository.findAll(any(Specification.class))).thenReturn(List.of(new Payment()));

        List<Payment> list = service.listAll(null, doc, null);

        assertEquals(1, list.size());
        verify(repository).findAll(any(Specification.class));
    }

    @Test
    @DisplayName("Deve listar todos os pagamentos quando nenhum filtro for informado")
    void shouldListAllPayments() {
        when(repository.findAll(any(Specification.class))).thenReturn(List.of(new Payment(), new Payment()));

        List<Payment> list = service.listAll(null, null, null);

        assertEquals(2, list.size());
        verify(repository).findAll(any(Specification.class));
    }
}