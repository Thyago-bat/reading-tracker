package br.edu.unifal.tracker.controller;

import br.edu.unifal.tracker.service.ApiProblem;
import br.edu.unifal.tracker.service.ApiProblem.FieldError;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tools.jackson.core.JacksonException;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

// Converte erros da API em JSON para o formulário exibir a mensagem.
@RestControllerAdvice
public class ApiErrors {
    public record ErrorBody(int status, String message, List<FieldError> errors) {}

    @ExceptionHandler(ApiProblem.class)
    ResponseEntity<ErrorBody> domain(ApiProblem problem) {
        return respond(problem.status(), problem.getMessage(), problem.errors());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorBody> validation(MethodArgumentNotValidException problem) {
        var errors = problem.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldError(error.getField(), error.getDefaultMessage())).toList();
        return respond(400, "Validation failed", errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ErrorBody> json(HttpMessageNotReadableException problem) {
        if (problem.getCause() instanceof JacksonException jackson) {
            String field = jackson.getPath().stream().map(JacksonException.Reference::getPropertyName)
                    .filter(Objects::nonNull).collect(Collectors.joining("."));
            if (!field.isEmpty()) {
                return respond(400, "Validation failed", List.of(new FieldError(field, "Invalid value or format.")));
            }
        }
        return respond(400, "Send a valid JSON object.", List.of());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<ErrorBody> path(MethodArgumentTypeMismatchException problem) {
        return respond(400, "Invalid identifier.", List.of(new FieldError(problem.getName(), "Use an integer ID.")));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ErrorBody> conflict() {
        return respond(409, "This change conflicts with existing records.", List.of());
    }

    private static ResponseEntity<ErrorBody> respond(int status, String message, List<FieldError> errors) {
        return ResponseEntity.status(status).body(new ErrorBody(status, message, errors));
    }
}
