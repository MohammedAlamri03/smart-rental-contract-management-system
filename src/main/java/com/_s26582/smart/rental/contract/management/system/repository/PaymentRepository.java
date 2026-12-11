package com._s26582.smart.rental.contract.management.system.repository;

import com._s26582.smart.rental.contract.management.system.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByContractUnitPropertyLandlordUsernameOrderByDueDateAsc(String username);

    Optional<Payment> findByIdAndContractUnitPropertyLandlordUsername(Long id, String username);
}
