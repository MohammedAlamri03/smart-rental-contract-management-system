package com._s26582.smart.rental.contract.management.system.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * One reminder shown on the home page ("Needs attention").
 * Reminders are not typed by anyone: they are created from the payments and contracts.
 *
 * type:
 *   overdue  -> a payment is late
 *   dueSoon  -> a payment is due in the next 7 days
 *   ending   -> a contract ends in the next 30 days (renew it?)
 * The text is written on the page in Arabic or English, using these values.
 */
public class Notification {

    private final String type;
    private final String tenantName;
    private final String unitLabel;
    private final BigDecimal amount;    // payments only
    private final LocalDate date;       // due date or contract end date
    private final long days;            // days late, or days left
    private final Long contractId;      // the page to open

    public Notification(String type, String tenantName, String unitLabel, BigDecimal amount,
                        LocalDate date, long days, Long contractId) {
        this.type = type;
        this.tenantName = tenantName;
        this.unitLabel = unitLabel;
        this.amount = amount;
        this.date = date;
        this.days = days;
        this.contractId = contractId;
    }

    /** CSS color of the reminder. */
    public String getColor() {
        if ("overdue".equals(type)) return "red";
        if ("dueSoon".equals(type)) return "amber";
        return "blue";
    }

    public String getType() { return type; }
    public String getTenantName() { return tenantName; }
    public String getUnitLabel() { return unitLabel; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getDate() { return date; }
    public long getDays() { return days; }
    public Long getContractId() { return contractId; }
}
