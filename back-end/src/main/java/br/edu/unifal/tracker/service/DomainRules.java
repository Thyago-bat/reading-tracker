package br.edu.unifal.tracker.service;

import br.edu.unifal.tracker.model.TrackerData.Author;
import br.edu.unifal.tracker.model.TrackerData.Book;
import br.edu.unifal.tracker.model.TrackerData.Reading;
import br.edu.unifal.tracker.service.ApiProblem.FieldError;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

final class DomainRules {
    static final String WANT = "Want to read";
    private static final Set<String> STATUSES = Set.of(WANT, "Reading", "Paused", "Read", "Abandoned");
    private static final Set<String> FORMS = Set.of("Novel", "Novella", "Short Story",
            "Short Story Collection", "Play", "Essay", "Treatise", "Diary", "Graphic Novel");
    private static final Set<String> MODES = Set.of("Prose", "Drama", "Poetry", "Sequential Art");
    private static final Set<String> CONTENTS = Set.of("Fiction", "Non-fiction");
    private static final Set<String> PRIORITIES = Set.of("Low", "Medium", "High");
    private static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");

    private DomainRules() {}

    static String nameKey(String name) {
        return name.strip().toUpperCase(Locale.ROOT).toLowerCase(Locale.ROOT);
    }

    static void author(Author input) {
        List<FieldError> errors = new ArrayList<>();
        if (input.birthDate() != null && input.birthDate().isAfter(LocalDate.now(ZONE))) {
            errors.add(new FieldError("birthDate", "Birth date cannot be in the future."));
        }
        if (input.birthDate() != null && input.deathDate() != null
                && !input.deathDate().isAfter(input.birthDate())) {
            errors.add(new FieldError("deathDate", "Death date must be after birth date."));
        }
        check(errors);
    }

    static void book(Book input) {
        List<FieldError> errors = new ArrayList<>();
        Integer year = input.publicationYear();
        if (year != null && (year == 0 || year > LocalDate.now(ZONE).getYear())) {
            errors.add(new FieldError("publicationYear", "Choose a year up to the current year, excluding year 0."));
        }
        allowed(errors, "form", input.form(), FORMS);
        allowed(errors, "mode", input.mode(), MODES);
        allowed(errors, "content", input.content(), CONTENTS);
        check(errors);
    }

    // O status determina quais campos de leitura podem ser preenchidos.
    static void reading(Reading input, Integer publicationYear, String prefix) {
        List<FieldError> errors = new ArrayList<>();
        String status = input.status();
        boolean finished = "Read".equals(status) || "Abandoned".equals(status);
        if (status == null || !STATUSES.contains(status)) {
            errors.add(new FieldError("status", "Choose a valid status."));
        }
        Integer year = input.yearRead();
        if (year == null && "Read".equals(status)) {
            errors.add(new FieldError("yearRead", "Year read is required when status is Read."));
        } else if (year != null) {
            if (!finished) {
                errors.add(new FieldError("yearRead", "Year read is allowed only for Read or Abandoned."));
            } else if (year == 0 || year > LocalDate.now(ZONE).getYear()) {
                errors.add(new FieldError("yearRead", "Choose a year up to the current year, excluding year 0."));
            } else if (publicationYear != null && year < publicationYear) {
                errors.add(new FieldError("yearRead", "Year read cannot be earlier than publication year."));
            }
        }
        BigDecimal grade = input.grade();
        if (grade != null) {
            if (!finished) {
                errors.add(new FieldError("grade", "Grade is allowed only for Read or Abandoned."));
            } else if (grade.signum() < 0 || grade.compareTo(BigDecimal.TEN) > 0
                    || grade.remainder(new BigDecimal("0.5")).signum() != 0) {
                errors.add(new FieldError("grade", "Grade must be from 0 to 10 in steps of 0.5."));
            }
        }
        if (input.priority() != null) {
            if (!WANT.equals(status)) {
                errors.add(new FieldError("priority", "Priority is allowed only for Want to read."));
            } else {
                allowed(errors, "priority", input.priority(), PRIORITIES);
            }
        }
        check(errors.stream().map(error -> new FieldError(prefix + error.field(), error.message())).toList());
    }

    private static void allowed(List<FieldError> errors, String field, String value, Set<String> options) {
        if (value != null && !options.contains(value)) {
            errors.add(new FieldError(field, "Choose an allowed value."));
        }
    }

    private static void check(List<FieldError> errors) {
        if (!errors.isEmpty()) {
            throw new ApiProblem(400, "Validation failed", errors);
        }
    }
}
