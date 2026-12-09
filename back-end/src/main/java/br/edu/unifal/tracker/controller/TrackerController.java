package br.edu.unifal.tracker.controller;

import br.edu.unifal.tracker.model.TrackerData.*;
import br.edu.unifal.tracker.service.TrackerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Recebe as requisições HTTP e delega as regras de negócio ao serviço.
@RestController
@RequestMapping("/api")
public class TrackerController {
    private final TrackerService tracker;

    public TrackerController(TrackerService tracker) {
        this.tracker = tracker;
    }

    @GetMapping("/countries")
    public List<Named> countries() {
        return tracker.countries();
    }

    @GetMapping("/themes")
    public List<Named> themes() {
        return tracker.themes();
    }

    @PostMapping("/themes")
    @ResponseStatus(HttpStatus.CREATED)
    public Named createTheme(@Valid @RequestBody Named input) {
        return tracker.createTheme(input);
    }

    @GetMapping("/authors")
    public List<Author> authors() {
        return tracker.authors();
    }

    @GetMapping("/authors/{id}")
    public Author author(@PathVariable Long id) {
        return tracker.author(id);
    }

    @PostMapping("/authors")
    @ResponseStatus(HttpStatus.CREATED)
    public Author createAuthor(@Valid @RequestBody Author input) {
        return tracker.saveAuthor(null, input);
    }

    @PutMapping("/authors/{id}")
    public Author updateAuthor(@PathVariable Long id, @Valid @RequestBody Author input) {
        return tracker.saveAuthor(id, input);
    }

    @DeleteMapping("/authors/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAuthor(@PathVariable Long id) {
        tracker.deleteAuthor(id);
    }

    @GetMapping("/books")
    public List<Book> books() {
        return tracker.books();
    }

    @GetMapping("/books/{id}")
    public Book book(@PathVariable Long id) {
        return tracker.book(id);
    }

    @PostMapping("/books")
    @ResponseStatus(HttpStatus.CREATED)
    public Book createBook(@Valid @RequestBody BookInput input) {
        return tracker.saveBook(null, input);
    }

    @PutMapping("/books/{id}")
    public Book updateBook(@PathVariable Long id, @Valid @RequestBody BookInput input) {
        return tracker.saveBook(id, input);
    }

    @DeleteMapping("/books/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBook(@PathVariable Long id) {
        tracker.deleteBook(id);
    }

    @GetMapping("/books/{id}/readings")
    public List<Reading> bookReadings(@PathVariable Long id) {
        return tracker.bookReadings(id);
    }

    @PostMapping("/books/{id}/readings")
    @ResponseStatus(HttpStatus.CREATED)
    public Reading createReading(@PathVariable Long id, @Valid @RequestBody Reading input) {
        return tracker.createReading(id, input);
    }

    @GetMapping("/readings")
    public List<Reading> readings() {
        return tracker.readings();
    }

    @PutMapping("/readings/{id}")
    public Reading updateReading(@PathVariable Long id, @Valid @RequestBody Reading input) {
        return tracker.updateReading(id, input);
    }

    @DeleteMapping("/readings/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReading(@PathVariable Long id) {
        tracker.deleteReading(id);
    }

    @PostMapping("/reset")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reset() {
        tracker.reset();
    }
}
