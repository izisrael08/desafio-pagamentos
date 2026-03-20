package br.org.fadesp.desafio.pagamentos.controller;

import br.org.fadesp.desafio.pagamentos.model.Payment;
import br.org.fadesp.desafio.pagamentos.model.PaymentStatus;
import br.org.fadesp.desafio.pagamentos.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import br.org.fadesp.desafio.pagamentos.dto.PaymentRequest;

import java.util.List;

@RestController
@RequestMapping("/api/pagamentos")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService service;

    // Requisito 1: Receber Pagamento
    @PostMapping
    public ResponseEntity<Payment> create(@RequestBody @Valid PaymentRequest request) {
        Payment novoPagamento = service.createFromRequest(request);
        return ResponseEntity.ok(service.save(novoPagamento));
    }

    // Requisito 2: Atualizar Status
    @PatchMapping("/{id}/status")
    public ResponseEntity<Payment> updateStatus(
            @PathVariable Long id,
            @RequestParam PaymentStatus novoStatus) {
        return ResponseEntity.ok(service.updateStatus(id, novoStatus));
    }

    // Requisito 3: Listar com Filtros
    @GetMapping
    public ResponseEntity<List<Payment>> list(
            @RequestParam(required = false) Integer debito,
            @RequestParam(required = false) String documento,
            @RequestParam(required = false) PaymentStatus status) {
        return ResponseEntity.ok(service.listAll(debito, documento, status));
    }

    // Requisito 4: Exclusão Lógica
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.softDelete(id);
        return ResponseEntity.noContent().build();
    }
}