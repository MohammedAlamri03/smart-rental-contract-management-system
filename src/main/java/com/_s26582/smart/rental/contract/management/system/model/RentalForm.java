package com._s26582.smart.rental.contract.management.system.model;

import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * The "Rent out a unit" form: ONE form that creates everything together:
 *   - the tenant (new one, or choose an existing one)
 *   - the contract (unit, rent, dates)
 *   - the payment schedule (created automatically from the contract)
 */
public class RentalForm {

    // ----- 1. The unit -----
    private Long unitId;

    // ----- 2. The tenant -----
    private String tenantMode = "new";   // "new" = type the tenant's details, "existing" = choose from the list
    private Long tenantId;               // used when tenantMode = "existing"
    private String fullName;             // used when tenantMode = "new"
    private String phone = "+968 ";
    private String email;
    private String idNumber;

    // ----- 3. Rent and period -----
    private BigDecimal monthlyRent;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    private String paymentFrequency = "Monthly";
    private BigDecimal securityDeposit;
    private String notes;

    public boolean isNewTenant() {
        return !"existing".equals(tenantMode);
    }

    /** The contract part of this form (the tenant id is added after the tenant is found or created). */
    public ContractForm toContractForm() {
        ContractForm form = new ContractForm();
        form.setUnitId(unitId);
        form.setMonthlyRent(monthlyRent);
        form.setStartDate(startDate);
        form.setEndDate(endDate);
        form.setPaymentFrequency(paymentFrequency);
        form.setSecurityDeposit(securityDeposit);
        form.setNotes(notes);
        return form;
    }

    // ===== Getters and setters =====

    public Long getUnitId() { return unitId; }
    public void setUnitId(Long unitId) { this.unitId = unitId; }

    public String getTenantMode() { return tenantMode; }
    public void setTenantMode(String tenantMode) { this.tenantMode = tenantMode; }

    public Long getTenantId() { return tenantId; }
    public void setTenantId(Long tenantId) { this.tenantId = tenantId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String idNumber) { this.idNumber = idNumber; }

    public BigDecimal getMonthlyRent() { return monthlyRent; }
    public void setMonthlyRent(BigDecimal monthlyRent) { this.monthlyRent = monthlyRent; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public String getPaymentFrequency() { return paymentFrequency; }
    public void setPaymentFrequency(String paymentFrequency) { this.paymentFrequency = paymentFrequency; }

    public BigDecimal getSecurityDeposit() { return securityDeposit; }
    public void setSecurityDeposit(BigDecimal securityDeposit) { this.securityDeposit = securityDeposit; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
