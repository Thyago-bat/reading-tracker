package br.edu.unifal.tracker.repository;

import br.edu.unifal.tracker.model.Catalog.Author;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuthorRepository extends JpaRepository<Author, Long> {
    Optional<Author> findByNameKey(String nameKey);
}
