package br.edu.unifal.tracker.service;

import java.util.List;

public class ApiProblem extends RuntimeException {
    public record FieldError(String field, String message) {}

    private final int status;
    private final List<FieldError> errors;

    public ApiProblem(int status, String message, List<FieldError> errors) {
        super(message);
        this.status = status;
        this.errors = List.copyOf(errors);
    }

    public int status() {
        return status;
    }

    public List<FieldError> errors() {
        return errors;
    }

    public static ApiProblem invalid(String field, String message) {
        return new ApiProblem(400, "Validation failed", List.of(new FieldError(field, message)));
    }

    public static ApiProblem missing(String resource) {
        return new ApiProblem(404, resource + " not found.", List.of());
    }

    public static ApiProblem conflict(String message) {
        return new ApiProblem(409, message, List.of());
    }
}
