package com._s26582.smart.rental.contract.management.system.repository;

import com._s26582.smart.rental.contract.management.system.model.Unit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UnitRepository extends JpaRepository<Unit, Long> {

    Optional<Unit> findByIdAndPropertyLandlordUsername(Long id, String username);

    boolean existsByPropertyIdAndUnitNumberIgnoreCaseAndIdNot(Long propertyId, String unitNumber, Long id);

    boolean existsByPropertyIdAndUnitNumberIgnoreCase(Long propertyId, String unitNumber);
}
