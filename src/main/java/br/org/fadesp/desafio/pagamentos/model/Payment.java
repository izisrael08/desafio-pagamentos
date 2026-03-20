package br.org.fadesp.desafio.pagamentos.model;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Entity
@Table(name = "payments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer debitoCodigo;

    @Column(nullable = false)
    private String pagadorDocumento; // CPF ou CNPJ

    @Enumerated(EnumType.STRING) // Importante para salvar o texto no banco
    @Column(nullable = false)
    private PaymentMethod metodoPagamento;

    private String cartaoNumero; // Opcional conforme o método

    @Column(nullable = false)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

//Método auxiliar para facilitar o status inicial
    @PrePersist
    public void prePersist() {
        if (this.status == null) {
            this.status = PaymentStatus.PENDENTE;
        }
    }
}
