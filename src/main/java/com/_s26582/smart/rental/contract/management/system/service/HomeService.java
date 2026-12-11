package com._s26582.smart.rental.contract.management.system.service;

import com._s26582.smart.rental.contract.management.system.model.Payment;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.YearMonth;

/**
 * Numbers for the home page. Everything is calculated from the real data.
 */
@Service
public class HomeService {

    private final PropertyService propertyService;
    private final PaymentService paymentService;
    private final ReportService reportService;

    public HomeService(PropertyService propertyService, PaymentService paymentService, ReportService reportService) {
        this.propertyService = propertyService;
        this.paymentService = paymentService;
        this.reportService = reportService;
    }

    public int propertyCount()   { return propertyService.findAll().size(); }
    public int unitCount()       { return propertyService.countUnits(); }
    public int occupiedUnits()   { return propertyService.countOccupiedUnits(); }

    /** Money received this month. */
    public BigDecimal incomeThisMonth() {
        YearMonth month = YearMonth.now();
        return reportService.income(month.atDay(1), month.atEndOfMonth(), null);
    }

    /** All rent due this month (paid or not). */
    public BigDecimal expectedThisMonth() {
        BigDecimal total = BigDecimal.ZERO;
        YearMonth month = YearMonth.now();
        for (Payment p : paymentService.findAll()) {
            if (YearMonth.from(p.getDueDate()).equals(month)) total = total.add(p.getAmountDue());
        }
        return total;
    }

    public int overdueCount() {
        int count = 0;
        for (Payment p : paymentService.findAll()) if (p.isOverdue()) count++;
        return count;
    }

    public BigDecimal overdueAmount() {
        BigDecimal total = BigDecimal.ZERO;
        for (Payment p : paymentService.findAll()) if (p.isOverdue()) total = total.add(p.getAmountDue());
        return total;
    }
}
