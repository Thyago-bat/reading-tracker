package br.edu.unifal.tracker.repository;

import br.edu.unifal.tracker.model.Catalog.Country;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CountryRepository extends JpaRepository<Country, Long> {}
