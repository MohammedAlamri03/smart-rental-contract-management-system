package com._s26582.smart.rental.contract.management.system.model;

import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * The values sent by the contract form (add / edit / renew).
 * The form sends ids (tenantId, unitId); the service turns them into real objects.
 */
public class ContractForm {

    private Long id;                 // empty = new contract
    private Long renewFromId;        // filled when renewing an old contract
    private String contractNumber;
    private Long tenantId;
    private Long unitId;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)   // reads "2026-11-29" from <input type="date">
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    private BigDecimal monthlyRent;
    private String paymentFrequency = "Monthly";
    private BigDecimal securityDeposit;
    private String notes;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getRenewFromId() { return renewFromId; }
    public void setRenewFromId(Long renewFromId) { this.renewFromId = renewFromId; }

    public String getContractNumber() { return contractNumber; }
    public void setContractNumber(String contractNumber) { this.contractNumber = contractNumber; }

    public Long getTenantId() { return tenantId; }
    public void setTenantId(Long tenantId) { this.tenantId = tenantId; }

    public Long getUnitId() { return unitId; }
    public void setUnitId(Long unitId) { this.unitId = unitId; }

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
}
