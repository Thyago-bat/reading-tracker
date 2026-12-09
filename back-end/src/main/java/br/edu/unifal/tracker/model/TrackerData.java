package br.edu.unifal.tracker.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class TrackerData {
    private TrackerData() {}

    public record Named(Long id, @NotBlank(message = "Name is required.")
                                    @Size(max = 255) String name) {}

    public record Author(Long id, @NotBlank(message = "Name is required.")
                                     @Size(max = 255) String name,
                         Long countryId, LocalDate birthDate, LocalDate deathDate) {}

    public record Book(Long id, @NotBlank(message = "Title is required.")
                                   @Size(max = 255) String title,
                       List<Long> authorIds, Integer publicationYear,
                       String form, String mode, String content, List<Long> themeIds) {}

    // The write shape includes optional catalog entries and the first reading.
    public record BookInput(@NotBlank(message = "Title is required.")
                            @Size(max = 255) String title,
                            List<Long> authorIds, Integer publicationYear,
                            String form, String mode, String content, List<Long> themeIds,
                            List<@NotBlank @Size(max = 255) String> newAuthors,
                            List<@NotBlank @Size(max = 255) String> newThemes,
                            @Valid Reading firstReading) {
        public Book book() {
            return new Book(null, title, authorIds, publicationYear, form, mode, content, themeIds);
        }
    }

    public record Reading(Long id, Long bookId, String status, Integer yearRead,
                          BigDecimal grade, String recommendedBy, String priority, String notes) {}

    public record Seed(List<Named> countries, List<Named> themes,
                       List<Author> authors, List<Book> books, List<Reading> readings) {}
}
