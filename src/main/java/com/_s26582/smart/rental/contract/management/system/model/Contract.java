package com._s26582.smart.rental.contract.management.system.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A rental contract: one TENANT rents one UNIT from a start date to an end date.
 *
 * The status is not saved. It is calculated from the dates every time:
 *   Terminated    -> the landlord ended the contract early
 *   Renewed       -> a new contract was made to continue this one
 *   Upcoming      -> the start date is in the future
 *   Expired       -> the end date has passed
 *   Expiring Soon -> 30 days or less left
 *   Active        -> running normally
 */
@Entity
@Table(name = "contracts")
public class Contract {

    public static final List<String> FREQUENCIES = Arrays.asList("Monthly", "Quarterly", "Semi-annually", "Annually");
    public static final List<String> STATUSES = Arrays.asList("Active", "Expiring Soon", "Upcoming", "Expired", "Renewed", "Terminated");
    public static final int EXPIRING_SOON_DAYS = 30;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "contract_number", nullable = false, length = 30)
    private String contractNumber;      // e.g. "RC-2026-0001"

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id")
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "unit_id")
    private Unit unit;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "monthly_rent", nullable = false, precision = 10, scale = 3)
    private BigDecimal monthlyRent;

    @Column(name = "payment_frequency", nullable = false, length = 20)
    private String paymentFrequency;    // Monthly, Quarterly, Semi-annually, Annually

    @Column(name = "security_deposit", precision = 10, scale = 3)
    private BigDecimal securityDeposit;

    @Column(length = 500)
    private String notes;

    @Column(nullable = false)
    private boolean terminated;

    @Column(name = "termination_date")
    private LocalDate terminationDate;

    @Column(nullable = false)
    private boolean renewed;

    @Column(name = "document_name", length = 150)
    private String documentName;        // original name of the uploaded file (e.g. "contract.pdf")

    @Column(name = "document_file", length = 150)
    private String documentFile;        // name of the file saved on the server

    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dueDate")
    private List<Payment> payments = new ArrayList<>();

    // ===================== CALCULATED VALUES =====================

    public String getStatus() {
        LocalDate today = LocalDate.now();
        if (terminated) return "Terminated";
        if (renewed) return "Renewed";
        if (today.isBefore(startDate)) return "Upcoming";
        if (today.isAfter(endDate)) return "Expired";
        if (getDaysLeft() <= EXPIRING_SOON_DAYS) return "Expiring Soon";
        return "Active";
    }

    /** The status without spaces, used to find its translation: "Expiring Soon" -> "ExpiringSoon". */
    public String getStatusKey() {
        return getStatus().replace(" ", "");
    }

    /** Color used for the status label (CSS class). */
    public String getStatusColor() {
        switch (getStatus()) {
            case "Active":        return "green";
            case "Expiring Soon": return "amber";
            case "Expired":       return "red";
            case "Terminated":    return "gray";
            default:              return "blue";   // Upcoming, Renewed
        }
    }

    /** True when the tenant is living in the unit today (used for occupancy). */
    public boolean isCurrent() {
        LocalDate today = LocalDate.now();
        return !terminated && !today.isBefore(startDate) && !today.isAfter(endDate);
    }

    /** A contract can be renewed, edited or terminated only while it is still "open". */
    public boolean isOpen() {
        return !terminated && !renewed;
    }

    public long getDaysLeft() {
        return ChronoUnit.DAYS.between(LocalDate.now(), endDate);
    }

    /** Number of months paid in each payment. */
    public int getMonthsPerPayment() {
        if ("Quarterly".equals(paymentFrequency)) return 3;
        if ("Semi-annually".equals(paymentFrequency)) return 6;
        if ("Annually".equals(paymentFrequency)) return 12;
        return 1;
    }

    /** Amount of each payment, e.g. quarterly = rent x 3. */
    public BigDecimal getInstallmentAmount() {
        return monthlyRent.multiply(BigDecimal.valueOf(getMonthsPerPayment()));
    }

    /** "Al Khuwair Tower · Apt 101" or just "Qurum Villa 7" for a single property. */
    public String getUnitLabel() {
        Property property = getProperty();
        if (property == null) return "-";
        return property.isBuilding() ? property.getName() + " · " + unit.getUnitNumber() : property.getName();
    }

    public boolean isHasDocument() {
        return documentFile != null;
    }

    // ===================== GETTERS AND SETTERS =====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getContractNumber() { return contractNumber; }
    public void setContractNumber(String contractNumber) { this.contractNumber = contractNumber; }

    public Tenant getTenant() { return tenant; }
    public void setTenant(Tenant tenant) { this.tenant = tenant; }

    /** The property of the rented unit. */
    public Property getProperty() { return unit == null ? null : unit.getProperty(); }

    public List<Payment> getPayments() { return payments; }

    public Unit getUnit() { return unit; }
    public void setUnit(Unit unit) { this.unit = unit; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public BigDecimal getMonthlyRent() { return monthlyRent; }
    public void setMonthlyRent(BigDecimal monthlyRent) { this.monthlyRent = monthlyRent; }

    public String getPaymentFrequency() { return paymentFrequency; }
    public void setPaymentFrequency(String paymentFrequency) { this.paymentFrequency = paymentFrequency; }

    public BigDecimal getSecurityDeposit() { return securityDeposit; }
    public void setSecurityDeposit(BigDecimal securityDeposit) { this.securityDeposit = securityDeposit; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public boolean isTerminated() { return terminated; }
    public void setTerminated(boolean terminated) { this.terminated = terminated; }

    public LocalDate getTerminationDate() { return terminationDate; }
    public void setTerminationDate(LocalDate terminationDate) { this.terminationDate = terminationDate; }

    public boolean isRenewed() { return renewed; }
    public void setRenewed(boolean renewed) { this.renewed = renewed; }

    public String getDocumentName() { return documentName; }
    public void setDocumentName(String documentName) { this.documentName = documentName; }

    public String getDocumentFile() { return documentFile; }
    public void setDocumentFile(String documentFile) { this.documentFile = documentFile; }
}
