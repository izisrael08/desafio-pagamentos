package br.org.fadesp.desafio.pagamentos.exception;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Arrays;
import java.util.stream.Collectors;

@RestControllerAdvice
public class RestExceptionHandler {

    // 1. Trata erros de lógica de negócio (Exceptions lançadas no Service)
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleBusinessException(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    // 2. Trata erros de validação (Campos @NotNull, @Positive e o @AssertTrue do DTO)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleValidationExceptions(MethodArgumentNotValidException ex) {
        String errors = ex.getBindingResult()
                .getAllErrors() // Alterado de getFieldErrors para pegar também o @AssertTrue
                .stream()
                .map(error -> {
                    // Se for erro de campo (ex: valor negativo)
                    if (error instanceof org.springframework.validation.FieldError fieldError) {
                        return fieldError.getField() + ": " + fieldError.getDefaultMessage();
                    }
                    // Se for erro global (ex: o @AssertTrue que valida o cruzamento de campos)
                    return error.getDefaultMessage();
                })
                .collect(Collectors.joining(" | "));

        return ResponseEntity.badRequest().body("Erro de validação: " + errors);
    }

    // 3. Trata erros de leitura do JSON (Como o "cartaocredit" escrito errado ou tipos trocados)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<String> handleInvalidFormat(HttpMessageNotReadableException ex) {
        String message = "Erro na leitura da requisição. Verifique o formato do JSON.";

        // Se o erro for especificamente um valor inválido para o Enum
        if (ex.getCause() instanceof InvalidFormatException ife) {
            if (ife.getTargetType().isEnum()) {
                String fieldName = ife.getPath().isEmpty() ? "campo" : ife.getPath().get(0).getFieldName();
                String acceptedValues = Arrays.toString(ife.getTargetType().getEnumConstants());

                message = String.format("Valor inválido para o campo '%s'. Valores aceitos: %s",
                        fieldName, acceptedValues.toLowerCase());
            }
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(message);
    }
}