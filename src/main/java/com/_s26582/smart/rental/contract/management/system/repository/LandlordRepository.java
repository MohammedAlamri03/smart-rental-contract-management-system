package com._s26582.smart.rental.contract.management.system.repository;

import com._s26582.smart.rental.contract.management.system.model.Landlord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Reads and writes the "landlords" table.
 *
 * We only write the method NAMES. Spring Data JPA creates the SQL from the name, for example:
 *   findByUsernameIgnoreCase("ali")  ->  SELECT * FROM landlords WHERE lower(username) = lower('ali')
 * save(), findAll(), deleteById() ... come ready from JpaRepository.
 */
public interface LandlordRepository extends JpaRepository<Landlord, Long> {

    Optional<Landlord> findByUsernameIgnoreCase(String username);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByEmailIgnoreCase(String email);
}
