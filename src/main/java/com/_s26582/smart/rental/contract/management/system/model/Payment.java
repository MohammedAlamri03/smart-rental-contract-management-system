package com._s26582.smart.rental.contract.management.system.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * One rent payment that a tenant must pay (one line of the contract's payment schedule).
 * Payments are created automatically when a contract is saved.
 *
 * state (saved in the database, chosen by the landlord):
 *   Auto      = default. When the due date comes, the payment counts as PAID automatically.
 *   Paid      = the landlord recorded it (date, amount, method).
 *   Late      = the landlord says the tenant did not pay -> it shows as late.
 *   Postponed = the due date was moved to a later date. On the new date it is paid automatically.
 *
 * status (calculated, shown on the pages):  Paid / Overdue / Postponed / Pending
 */
@Entity
@Table(name = "payments")
public class Payment {

    public static final String AUTO = "Auto";
    public static final String PAID = "Paid";
    public static final String LATE = "Late";
    public static final String POSTPONED = "Postponed";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contract_id")
    private Contract contract;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "amount_due", nullable = false, precision = 10, scale = 3)
    private BigDecimal amountDue;

    @Column(name = "paid_date")
    private LocalDate paidDate;      // only for state "Paid"

    @Column(name = "amount_paid", precision = 10, scale = 3)
    private BigDecimal amountPaid;   // only for state "Paid"

    @Column(length = 20)
    private String method;           // Cash, Transfer, Cheque, Card (only for state "Paid")

    @Column(nullable = false, length = 20)
    private String state = AUTO;

    public Payment() {
    }

    public Payment(Contract contract, LocalDate dueDate, BigDecimal amountDue) {
        this.contract = contract;
        this.dueDate = dueDate;
        this.amountDue = amountDue;
    }

    // ===== Calculated values =====

    /** The due date has come (today or before). */
    public boolean isDue() {
        return !dueDate.isAfter(LocalDate.now());
    }

    /** Recorded by the landlord, or paid automatically on its due date. */
    public boolean isPaid() {
        if (PAID.equals(state)) return true;
        return (AUTO.equals(state) || POSTPONED.equals(state)) && isDue();
    }

    /** Paid automatically (not recorded by the landlord). */
    public boolean isAutoPaid() {
        return isPaid() && !PAID.equals(state);
    }

    /** Marked as late by the landlord and the due date has come. */
    public boolean isOverdue() {
        return LATE.equals(state) && isDue();
    }

    public String getStatus() {
        if (isPaid()) return "Paid";
        if (isOverdue()) return "Overdue";
        if (POSTPONED.equals(state)) return "Postponed";
        return "Pending";
    }

    public String getStatusColor() {
        if (isPaid()) return "green";
        if (isOverdue()) return "red";
        if (POSTPONED.equals(state)) return "blue";
        return "amber";
    }

    /** Date the money was received: the recorded date, or the due date when paid automatically. */
    public LocalDate getReceivedDate() {
        if (!isPaid()) return null;
        return PAID.equals(state) ? paidDate : dueDate;
    }

    /** Money received: the recorded amount, or the full amount when paid automatically. */
    public BigDecimal getReceivedAmount() {
        if (!isPaid()) return BigDecimal.ZERO;
        return PAID.equals(state) ? amountPaid : amountDue;
    }

    /** Positive = days late, 0 = due today, negative = days until due. */
    public long getDaysLate() {
        return ChronoUnit.DAYS.between(dueDate, LocalDate.now());
    }

    // ===== Getters and setters =====

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Contract getContract() { return contract; }
    public void setContract(Contract contract) { this.contract = contract; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public BigDecimal getAmountDue() { return amountDue; }
    public void setAmountDue(BigDecimal amountDue) { this.amountDue = amountDue; }

    public LocalDate getPaidDate() { return paidDate; }
    public void setPaidDate(LocalDate paidDate) { this.paidDate = paidDate; }

    public BigDecimal getAmountPaid() { return amountPaid; }
    public void setAmountPaid(BigDecimal amountPaid) { this.amountPaid = amountPaid; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

}
