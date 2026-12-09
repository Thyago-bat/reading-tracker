package br.edu.unifal.tracker.repository;

import br.edu.unifal.tracker.model.Catalog.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// O JpaRepository fornece o CRUD. A consulta abaixo encontra os livros vinculados a um autor.
public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByAuthors_IdOrderById(Long authorId);
}
