package br.edu.unifal.tracker.repository;

import br.edu.unifal.tracker.model.Catalog.Theme;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ThemeRepository extends JpaRepository<Theme, Long> {
    Optional<Theme> findByNameKey(String nameKey);
}
