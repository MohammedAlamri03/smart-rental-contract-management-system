package com._s26582.smart.rental.contract.management.system.repository;

import com._s26582.smart.rental.contract.management.system.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByPropertyLandlordUsernameOrderByDateDescIdDesc(String username);

    Optional<Expense> findByIdAndPropertyLandlordUsername(Long id, String username);
}
