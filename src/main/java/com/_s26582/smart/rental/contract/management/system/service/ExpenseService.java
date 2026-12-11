package com._s26582.smart.rental.contract.management.system.service;

import com._s26582.smart.rental.contract.management.system.config.CurrentUser;
import com._s26582.smart.rental.contract.management.system.model.Expense;
import com._s26582.smart.rental.contract.management.system.model.Property;
import com._s26582.smart.rental.contract.management.system.repository.ExpenseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * Property expenses (maintenance, utilities, repairs ...).
 */
@Service
@Transactional
public class ExpenseService {

    public static final List<String> CATEGORIES = Arrays.asList("Maintenance", "Utilities", "Repairs", "Cleaning", "Other");

    private final ExpenseRepository expenseRepository;
    private final PropertyService propertyService;

    public ExpenseService(ExpenseRepository expenseRepository, PropertyService propertyService) {
        this.expenseRepository = expenseRepository;
        this.propertyService = propertyService;
    }

    /** The expenses of the logged-in landlord, newest first. */
    @Transactional(readOnly = true)
    public List<Expense> findAll() {
        return expenseRepository.findByPropertyLandlordUsernameOrderByDateDescIdDesc(CurrentUser.username());
    }

    /** Adds a new expense (id empty) or edits one of my expenses. */
    public void save(Long id, Long propertyId, String category, String description, BigDecimal amount, LocalDate date) {
        Property property = propertyService.findById(propertyId).orElse(null);
        check(property != null, "error.property");
        check(CATEGORIES.contains(category), "error.category");
        check(amount != null && amount.signum() > 0, "error.amount");
        check(date != null && !date.isAfter(LocalDate.now()), "error.futureDate");

        Expense expense = new Expense();
        if (id != null) {
            expense = expenseRepository.findByIdAndPropertyLandlordUsername(id, CurrentUser.username()).orElse(null);
            check(expense != null, "error.notFound");
        }
        expense.setProperty(property);
        expense.setCategory(category);
        expense.setDescription(description == null || description.trim().isEmpty() ? null : description.trim());
        expense.setAmount(amount);
        expense.setDate(date);
        expenseRepository.save(expense);
    }

    /** Only my own expenses can be deleted. */
    public void delete(Long id) {
        if (id == null) return;
        expenseRepository.findByIdAndPropertyLandlordUsername(id, CurrentUser.username()).ifPresent(expenseRepository::delete);
    }

    private void check(boolean condition, String message) {
        if (!condition) throw new IllegalArgumentException(message);
    }
}
