package com._s26582.smart.rental.contract.management.system.repository;

import com._s26582.smart.rental.contract.management.system.model.Contract;
import com._s26582.smart.rental.contract.management.system.model.Property;
import com._s26582.smart.rental.contract.management.system.model.Tenant;
import com._s26582.smart.rental.contract.management.system.model.Unit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ContractRepository extends JpaRepository<Contract, Long> {

    List<Contract> findByUnitPropertyLandlordUsernameOrderByStartDateDesc(String username);

    Optional<Contract> findByIdAndUnitPropertyLandlordUsername(Long id, String username);

    List<Contract> findByTenantOrderByStartDateDesc(Tenant tenant);

    List<Contract> findByUnitOrderByStartDateDesc(Unit unit);

    boolean existsByUnit(Unit unit);

    boolean existsByUnitProperty(Property property);
}
