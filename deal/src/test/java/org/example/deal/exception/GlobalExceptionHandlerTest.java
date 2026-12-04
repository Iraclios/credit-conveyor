package org.example.deal.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;
import org.example.deal.dto.ErrorDto;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    private ErrorDto body(ResponseEntity<Object> response) {
        return (ErrorDto) response.getBody();
    }

    @Test
    void handleCalculatorRejected_calculatorRejectedException_returns400() {
        ResponseEntity<Object> response = handler.handleCalculatorRejected(new CalculatorRejectedException("отказ"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(body(response).message()).isEqualTo("отказ");
        assertThat(body(response).status()).isEqualTo(400);
    }

    @Test
    void handleNotFound_statementNotFoundException_returns404() {
        UUID id = UUID.randomUUID();

        ResponseEntity<Object> response = handler.handleNotFound(new StatementNotFoundException(id));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(body(response).message()).contains(id.toString());
    }

    @Test
    void handleCalculatorUnavailable_calculatorUnavailableException_returns502() {
        ResponseEntity<Object> response =
                handler.handleCalculatorUnavailable(new CalculatorUnavailableException("недоступен", null));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
        assertThat(body(response).message()).isEqualTo("недоступен");
    }

    @Test
    void handleUnexpected_unexpectedException_returns500WithoutDetails() {
        ResponseEntity<Object> response = handler.handleUnexpected(new IllegalStateException("секрет"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(body(response).message()).doesNotContain("секрет");
    }

    @Test
    void handleExceptionInternal_methodArgumentNotValid_listsFieldErrors() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors())
                .thenReturn(List.of(
                        new FieldError("request", "amount", "должно быть не меньше 30000"),
                        new FieldError("request", "term", "должно быть не меньше 6")));

        ResponseEntity<Object> response = handler.handleExceptionInternal(
                ex, null, new HttpHeaders(), HttpStatus.BAD_REQUEST, mock(WebRequest.class));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(body(response).message()).contains("amount: ").contains("term: ");
    }

    @Test
    void handleExceptionInternal_problemDetailPresent_usesProblemDetailText() {
        ProblemDetail problem =
                ProblemDetail.forStatusAndDetail(HttpStatus.METHOD_NOT_ALLOWED, "метод не поддерживается");

        ResponseEntity<Object> response = handler.handleExceptionInternal(
                new RuntimeException("x"),
                problem,
                new HttpHeaders(),
                HttpStatus.METHOD_NOT_ALLOWED,
                mock(WebRequest.class));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED);
        assertThat(body(response).message()).isEqualTo("метод не поддерживается");
    }

    @Test
    void handleExceptionInternal_noProblemDetail_usesExceptionMessage() {
        ResponseEntity<Object> response = handler.handleExceptionInternal(
                new RuntimeException("причина"),
                null,
                new HttpHeaders(),
                HttpStatus.BAD_REQUEST,
                mock(WebRequest.class));

        assertThat(body(response).message()).isEqualTo("причина");
    }
}
