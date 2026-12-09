package br.edu.unifal.tracker.service;

import br.edu.unifal.tracker.model.Catalog;
import br.edu.unifal.tracker.model.TrackerData.*;
import br.edu.unifal.tracker.repository.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;

@Service
public class TrackerService {
    private static final Sort BY_ID = Sort.by("id");
    private static final Comparator<Reading> LOG_ORDER = Comparator
            .comparing(Reading::yearRead, Comparator.nullsLast(Comparator.reverseOrder()))
            .thenComparing(Reading::id);

    private final CountryRepository countries;
    private final ThemeRepository themes;
    private final AuthorRepository authors;
    private final BookRepository books;
    private final ReadingRepository readings;
    private final ObjectMapper mapper;
    private final TransactionTemplate writes;

    public TrackerService(CountryRepository countries, ThemeRepository themes,
                          AuthorRepository authors, BookRepository books, ReadingRepository readings,
                          ObjectMapper mapper, PlatformTransactionManager transactions) {
        this.countries = countries;
        this.themes = themes;
        this.authors = authors;
        this.books = books;
        this.readings = readings;
        this.mapper = mapper;
        this.writes = new TransactionTemplate(transactions);
    }

    // Cada gravação termina em uma transação antes que outra possa começar.
    private synchronized <T> T write(Supplier<T> operation) {
        return writes.execute(transaction -> operation.get());
    }

    @Transactional(readOnly = true)
    public List<Named> countries() {
        return countries.findAll(BY_ID).stream().map(country -> new Named(country.id, country.name)).toList();
    }

    @Transactional(readOnly = true)
    public List<Named> themes() {
        return themes.findAll(BY_ID).stream().map(theme -> new Named(theme.id, theme.name)).toList();
    }

    public Named createTheme(Named input) {
        return write(() -> {
            if (themes.findByNameKey(DomainRules.nameKey(input.name())).isPresent()) {
                throw ApiProblem.conflict("A theme with this name already exists.");
            }
            Catalog.Theme theme = saveTheme(input.name());
            return new Named(theme.id, theme.name);
        });
    }

    @Transactional(readOnly = true)
    public List<Author> authors() {
        return authors.findAll(BY_ID).stream().map(TrackerService::toAuthor).toList();
    }

    @Transactional(readOnly = true)
    public Author author(Long id) {
        return toAuthor(findAuthor(id));
    }

    public Author saveAuthor(Long id, Author input) {
        return write(() -> {
            Catalog.Author author = id == null ? new Catalog.Author() : findAuthor(id);
            DomainRules.author(input);
            String key = DomainRules.nameKey(input.name());
            if (authors.findByNameKey(key).filter(existing -> !existing.id.equals(id)).isPresent()) {
                throw ApiProblem.conflict("An author with this name already exists.");
            }
            Catalog.Country country = input.countryId() == null ? null : countries.findById(input.countryId())
                    .orElseThrow(() -> ApiProblem.invalid("countryId", "Choose a country from the list."));
            fillAuthor(author, input, country);
            return toAuthor(authors.save(author));
        });
    }

    public void deleteAuthor(Long id) {
        write(() -> {
            Catalog.Author author = findAuthor(id);
            List<String> titles = books.findByAuthors_IdOrderById(id).stream().map(book -> book.title).toList();
            if (!titles.isEmpty()) {
                throw ApiProblem.conflict("Author is linked to " + titles.size() + " book(s): "
                        + String.join(", ", titles));
            }
            authors.delete(author);
            return null;
        });
    }

    @Transactional(readOnly = true)
    public List<Book> books() {
        return books.findAll(BY_ID).stream().map(TrackerService::toBook).toList();
    }

    @Transactional(readOnly = true)
    public Book book(Long id) {
        return toBook(findBook(id));
    }

    public Book saveBook(Long id, BookInput input) {
        // Valida o livro e a primeira leitura antes de gravar também os novos autores e temas.
        return write(() -> {
            Catalog.Book book = id == null ? new Catalog.Book() : findBook(id);
            Book values = input.book();
            DomainRules.book(values);
            List<Catalog.Author> selectedAuthors = references(values.authorIds(), authors::findById, "authorIds");
            List<Catalog.Theme> selectedThemes = references(values.themeIds(), themes::findById, "themeIds");
            Reading first = input.firstReading();
            if (first != null) {
                if (id != null || first.bookId() != null) {
                    throw ApiProblem.invalid("firstReading", "A first reading is only available for a new book.");
                }
                DomainRules.reading(first, values.publicationYear(), "firstReading.");
            }
            Integer publication = values.publicationYear();
            if (id != null && publication != null && readings.findByBook_IdOrderById(id).stream()
                    .anyMatch(reading -> reading.yearRead != null && reading.yearRead < publication)) {
                throw ApiProblem.invalid("publicationYear", "Publication year cannot be later than an existing reading.");
            }
            addNamedEntries(input.newAuthors(), selectedAuthors, authors::findByNameKey, this::saveNewAuthor);
            addNamedEntries(input.newThemes(), selectedThemes, themes::findByNameKey, this::saveTheme);
            fillBook(book, values, selectedAuthors, selectedThemes);
            Catalog.Book saved = books.save(book);
            if (first != null) {
                Catalog.Reading reading = new Catalog.Reading();
                fillReading(reading, first, saved);
                readings.save(reading);
            }
            return toBook(saved);
        });
    }

    public void deleteBook(Long id) {
        write(() -> {
            Catalog.Book book = findBook(id);
            // Remove as leituras antes do livro, na mesma transação.
            readings.deleteByBook_Id(id);
            readings.flush();
            books.delete(book);
            return null;
        });
    }

    @Transactional(readOnly = true)
    public List<Reading> readings() {
        return readings.findAll().stream().map(TrackerService::toReading).sorted(LOG_ORDER).toList();
    }

    @Transactional(readOnly = true)
    public List<Reading> bookReadings(Long bookId) {
        findBook(bookId);
        return readings.findByBook_IdOrderById(bookId).stream()
                .map(TrackerService::toReading).sorted(LOG_ORDER).toList();
    }

    public Reading createReading(Long bookId, Reading input) {
        return write(() -> {
            Catalog.Book book = findBook(bookId);
            if (input.bookId() != null && !input.bookId().equals(bookId)) {
                throw ApiProblem.invalid("bookId", "Book must match the requested book.");
            }
            DomainRules.reading(input, book.publicationYear, "");
            Catalog.Reading reading = new Catalog.Reading();
            fillReading(reading, input, book);
            return toReading(readings.save(reading));
        });
    }

    public Reading updateReading(Long id, Reading input) {
        return write(() -> {
            Catalog.Reading reading = findReading(id);
            Catalog.Book book = input.bookId() == null ? reading.book : findBook(input.bookId());
            if (DomainRules.WANT.equals(reading.status) && !DomainRules.WANT.equals(input.status())) {
                inputValidationForTransition(input, book, reading);
            } else {
                DomainRules.reading(input, book.publicationYear, "");
                fillReading(reading, input, book);
            }
            return toReading(reading);
        });
    }

    private static void inputValidationForTransition(Reading input, Catalog.Book book, Catalog.Reading reading) {
        Reading transition = new Reading(input.id(), input.bookId(), input.status(), input.yearRead(), input.grade(),
                input.recommendedBy() == null ? reading.recommendedBy : input.recommendedBy(), null,
                input.notes() == null ? reading.notes : input.notes());
        DomainRules.reading(transition, book.publicationYear, "");
        fillReading(reading, transition, book);
    }

    public void deleteReading(Long id) {
        write(() -> {
            readings.delete(findReading(id));
            return null;
        });
    }

    public void seedIfEmpty() {
        write(() -> {
            // Os países indicam que a base inicial já foi carregada.
            if (countries.count() == 0) {
                importSeed();
            }
            return null;
        });
    }

    public void reset() {
        // Apaga os registros e importa o seed na mesma transação.
        write(() -> {
            readings.deleteAllInBatch();
            // Deleting through JPA removes the join-table rows as well.
            books.deleteAll();
            books.flush();
            authors.deleteAllInBatch();
            themes.deleteAllInBatch();
            countries.deleteAllInBatch();
            importSeed();
            return null;
        });
    }

    private void importSeed() {
        Seed seed;
        try (var stream = new ClassPathResource("seed.json").getInputStream()) {
            seed = mapper.readValue(stream, Seed.class);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not load the seed data.", e);
        }

        // Cada mapa liga o ID do JSON ao registro salvo com o ID gerado pelo banco.
        Map<Long, Catalog.Country> countriesBySeedId = new HashMap<>();
        for (Named input : seed.countries()) {
            Catalog.Country country = new Catalog.Country();
            country.name = input.name();
            countriesBySeedId.put(input.id(), countries.save(country));
        }
        Map<Long, Catalog.Theme> themesBySeedId = new HashMap<>();
        for (Named input : seed.themes()) {
            themesBySeedId.put(input.id(), saveTheme(input.name()));
        }
        Map<Long, Catalog.Author> authorsBySeedId = new HashMap<>();
        for (Author input : seed.authors()) {
            Catalog.Author author = new Catalog.Author();
            Catalog.Country country = input.countryId() == null ? null
                    : Objects.requireNonNull(countriesBySeedId.get(input.countryId()));
            fillAuthor(author, input, country);
            authorsBySeedId.put(input.id(), authors.save(author));
        }
        Map<Long, Catalog.Book> booksBySeedId = new HashMap<>();
        for (Book input : seed.books()) {
            Catalog.Book book = new Catalog.Book();
            fillBook(book, input, seedLinks(input.authorIds(), authorsBySeedId),
                    seedLinks(input.themeIds(), themesBySeedId));
            booksBySeedId.put(input.id(), books.save(book));
        }
        for (Reading input : seed.readings()) {
            Catalog.Reading reading = new Catalog.Reading();
            fillReading(reading, input, Objects.requireNonNull(booksBySeedId.get(input.bookId())));
            readings.save(reading);
        }
    }

    private static <T> List<T> seedLinks(List<Long> ids, Map<Long, T> saved) {
        return ids.stream().map(id -> Objects.requireNonNull(saved.get(id), "Unknown seed ID " + id)).toList();
    }

    private static <T> List<T> references(List<Long> ids,
                                         Function<Long, Optional<T>> find, String field) {
        List<T> result = new ArrayList<>();
        if (ids == null) {
            return result;
        }
        for (Long id : new LinkedHashSet<>(ids)) {
            if (id == null) {
                throw ApiProblem.invalid(field, "Choose existing records.");
            }
            result.add(find.apply(id).orElseThrow(() -> ApiProblem.invalid(field, "Choose existing records.")));
        }
        return result;
    }

    private static <T extends Catalog.UniqueName> void addNamedEntries(
            List<String> names, List<T> selection, Function<String, Optional<T>> find,
            Function<String, T> create) {
        if (names == null) return;
        for (String name : names) {
            T entry = find.apply(DomainRules.nameKey(name)).orElseGet(() -> create.apply(name));
            if (!selection.contains(entry)) {
                selection.add(entry);
            }
        }
    }

    private Catalog.Author saveNewAuthor(String name) {
        Catalog.Author author = new Catalog.Author();
        setName(author, name);
        return authors.save(author);
    }

    private Catalog.Theme saveTheme(String name) {
        Catalog.Theme theme = new Catalog.Theme();
        setName(theme, name);
        return themes.save(theme);
    }

    private static void setName(Catalog.UniqueName entry, String name) {
        entry.name = name.strip();
        entry.nameKey = DomainRules.nameKey(name);
    }

    private Catalog.Author findAuthor(Long id) {
        return authors.findById(id).orElseThrow(() -> ApiProblem.missing("Author"));
    }

    private Catalog.Book findBook(Long id) {
        return books.findById(id).orElseThrow(() -> ApiProblem.missing("Book"));
    }

    private Catalog.Reading findReading(Long id) {
        return readings.findById(id).orElseThrow(() -> ApiProblem.missing("Reading"));
    }

    private static void fillAuthor(Catalog.Author author, Author input, Catalog.Country country) {
        setName(author, input.name());
        author.country = country;
        author.birthDate = input.birthDate();
        author.deathDate = input.deathDate();
    }

    private static void fillBook(Catalog.Book book, Book input, List<Catalog.Author> authors,
                                 List<Catalog.Theme> themes) {
        book.title = input.title().strip();
        book.publicationYear = input.publicationYear();
        book.form = input.form();
        book.mode = input.mode();
        book.content = input.content();
        book.authors.clear();
        book.authors.addAll(authors);
        book.themes.clear();
        book.themes.addAll(themes);
    }

    private static void fillReading(Catalog.Reading reading, Reading input, Catalog.Book book) {
        reading.book = book;
        reading.status = input.status();
        reading.yearRead = input.yearRead();
        reading.grade = input.grade();
        reading.recommendedBy = input.recommendedBy();
        reading.priority = input.priority();
        reading.notes = input.notes();
    }

    private static Author toAuthor(Catalog.Author author) {
        return new Author(author.id, author.name, author.country == null ? null : author.country.id,
                author.birthDate, author.deathDate);
    }

    private static Book toBook(Catalog.Book book) {
        return new Book(book.id, book.title, book.authors.stream().map(author -> author.id).toList(),
                book.publicationYear, book.form, book.mode, book.content,
                book.themes.stream().map(theme -> theme.id).toList());
    }

    private static Reading toReading(Catalog.Reading reading) {
        return new Reading(reading.id, reading.book.id, reading.status, reading.yearRead,
                reading.grade, reading.recommendedBy, reading.priority, reading.notes);
    }
}
