package com.soap.integration.repos;

import com.soap.integration.entities.Country;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CountryRepo extends JpaRepository<Country, Long> {
    Optional<Country> findByIsoCode(String isoCode);
}
