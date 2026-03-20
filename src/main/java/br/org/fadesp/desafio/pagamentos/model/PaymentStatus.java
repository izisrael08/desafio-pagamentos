package br.org.fadesp.desafio.pagamentos.model;

public enum PaymentStatus {
    PENDENTE,
    PROCESSADO_SUCESSO,
    PROCESSADO_FALHA,
    INATIVO;

    // Regra do Requisito 2
    public boolean isValidTransition(PaymentStatus newStatus) {
        return switch (this) {
            case PENDENTE -> true; 
            case PROCESSADO_FALHA -> newStatus == PENDENTE; 
            case PROCESSADO_SUCESSO -> false; 
            case INATIVO -> false; 
            default -> false;
        };
    }
}


