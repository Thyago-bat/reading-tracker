package br.edu.unifal.tracker.repository;

import br.edu.unifal.tracker.model.Catalog.Reading;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReadingRepository extends JpaRepository<Reading, Long> {
    List<Reading> findByBook_IdOrderById(Long bookId);
    void deleteByBook_Id(Long bookId);
}
