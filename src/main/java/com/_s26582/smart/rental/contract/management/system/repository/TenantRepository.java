package com._s26582.smart.rental.contract.management.system.repository;

import com._s26582.smart.rental.contract.management.system.model.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TenantRepository extends JpaRepository<Tenant, Long> {

    List<Tenant> findByLandlordUsernameOrderByFullNameAsc(String username);

    Optional<Tenant> findByIdAndLandlordUsername(Long id, String username);

    Optional<Tenant> findByLandlordUsernameAndIdNumberIgnoreCase(String username, String idNumber);
}
