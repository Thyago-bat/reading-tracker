package br.edu.unifal.tracker.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class Catalog {
    private Catalog() {}

    @MappedSuperclass
    public abstract static class Record {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        public Long id;
    }

    @Entity
    @Table(name = "countries")
    public static class Country extends Record {
        @Column(nullable = false)
        public String name;
    }

    @MappedSuperclass
    public abstract static class UniqueName extends Record {
        @Column(nullable = false)
        public String name;

        @Column(nullable = false, unique = true, length = 1024)
        public String nameKey;
    }

    @Entity
    @Table(name = "themes")
    public static class Theme extends UniqueName {}

    @Entity
    @Table(name = "authors")
    public static class Author extends UniqueName {
        @ManyToOne
        public Country country;
        public LocalDate birthDate;
        public LocalDate deathDate;
    }

    @Entity
    @Table(name = "books")
    public static class Book extends Record {
        @Column(nullable = false)
        public String title;
        public Integer publicationYear;
        public String form;
        public String mode;
        public String content;

        @ManyToMany
        @OrderColumn
        public List<Author> authors = new ArrayList<>();

        @ManyToMany
        @OrderColumn
        public List<Theme> themes = new ArrayList<>();
    }

    @Entity
    @Table(name = "readings")
    public static class Reading extends Record {
        @ManyToOne(optional = false)
        public Book book;

        @Column(nullable = false)
        public String status;
        public Integer yearRead;

        @Column(precision = 3, scale = 1)
        public BigDecimal grade;

        @Lob
        public String recommendedBy;
        public String priority;

        @Lob
        public String notes;
    }
}
