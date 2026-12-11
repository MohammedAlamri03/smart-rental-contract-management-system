package com._s26582.smart.rental.contract.management.system.service;

import com._s26582.smart.rental.contract.management.system.model.Expense;
import com._s26582.smart.rental.contract.management.system.model.Payment;
import com._s26582.smart.rental.contract.management.system.model.Property;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Financial calculations for the Reports page.
 *
 * Rules (from the project requirements):
 *   - Income   = payments RECEIVED in the period (recorded, or paid automatically on the due date).
 *   - Net      = income - expenses in the same period.
 *   - "property" = null means all properties.
 */
@Service
public class ReportService {

    private final PaymentService paymentService;
    private final ExpenseService expenseService;
    private final PropertyService propertyService;

    public ReportService(PaymentService paymentService, ExpenseService expenseService, PropertyService propertyService) {
        this.paymentService = paymentService;
        this.expenseService = expenseService;
        this.propertyService = propertyService;
    }

    // ===================== TOTALS =====================

    /** Money received between "from" and "to". */
    public BigDecimal income(LocalDate from, LocalDate to, Property property) {
        BigDecimal total = BigDecimal.ZERO;
        for (Payment p : paymentService.findAll()) {
            if (p.isPaid() && inPeriod(p.getReceivedDate(), from, to) && matches(p.getContract().getProperty(), property)) {
                total = total.add(p.getReceivedAmount());
            }
        }
        return total;
    }

    public BigDecimal expenses(LocalDate from, LocalDate to, Property property) {
        BigDecimal total = BigDecimal.ZERO;
        for (Expense e : expenseService.findAll()) {
            if (inPeriod(e.getDate(), from, to) && matches(e.getProperty(), property)) {
                total = total.add(e.getAmount());
            }
        }
        return total;
    }

    // ===================== PER PROPERTY =====================

    public List<Row> propertyRows(LocalDate from, LocalDate to) {
        List<Row> rows = new ArrayList<>();
        for (Property p : propertyService.findAll()) {
            rows.add(new Row(p.getName(), income(from, to, p), expenses(from, to, p)));
        }
        return rows;
    }

    // ===================== HELPERS =====================

    private boolean inPeriod(LocalDate date, LocalDate from, LocalDate to) {
        return date != null && !date.isBefore(from) && !date.isAfter(to);
    }

    private boolean matches(Property itemProperty, Property filter) {
        return filter == null || itemProperty.getId().equals(filter.getId());
    }

    /** One line of the "by property" table. */
    public static class Row {
        private final String label;
        private final BigDecimal income;
        private final BigDecimal expenses;

        public Row(String label, BigDecimal income, BigDecimal expenses) {
            this.label = label;
            this.income = income;
            this.expenses = expenses;
        }

        public String getLabel() { return label; }
        public BigDecimal getIncome() { return income; }
        public BigDecimal getExpenses() { return expenses; }
        public BigDecimal getNet() { return income.subtract(expenses); }
    }
}
