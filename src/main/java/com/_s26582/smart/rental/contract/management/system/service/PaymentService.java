package com._s26582.smart.rental.contract.management.system.service;

import com._s26582.smart.rental.contract.management.system.config.CurrentUser;
import com._s26582.smart.rental.contract.management.system.model.Contract;
import com._s26582.smart.rental.contract.management.system.model.Payment;
import com._s26582.smart.rental.contract.management.system.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Rent payments.
 *
 * When a contract is saved, its schedule gets one payment for every due date
 * (every month, every 3 months ... depending on the contract).
 * On its due date a payment counts as paid automatically.
 * The landlord can change any payment at any time: record it, mark it late, postpone it,
 * change the amount or the date, or set it back to automatic.
 */
@Service
@Transactional
public class PaymentService {

    public static final List<String> METHODS = Arrays.asList("Cash", "Transfer", "Cheque", "Card");   // translated on the page
    public static final List<String> STATES = Arrays.asList(Payment.AUTO, Payment.PAID, Payment.LATE, Payment.POSTPONED);

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    // ===================== READ =====================

    /** The payments of the logged-in landlord, nearest due date first. */
    @Transactional(readOnly = true)
    public List<Payment> findAll() {
        return paymentRepository.findByContractUnitPropertyLandlordUsernameOrderByDueDateAsc(CurrentUser.username());
    }

    /** One of my payments, or null. */
    @Transactional(readOnly = true)
    public Payment findById(Long id) {
        if (id == null) return null;
        return paymentRepository.findByIdAndContractUnitPropertyLandlordUsername(id, CurrentUser.username()).orElse(null);
    }

    /** Payments of one contract (the caller already checked that the contract is mine). */
    public List<Payment> findByContract(Contract contract) {
        return contract.getPayments();
    }

    public boolean hasPaidPayments(Contract contract) {
        for (Payment payment : contract.getPayments()) {
            if (payment.isPaid()) return true;
        }
        return false;
    }

    // ===================== SCHEDULE =====================

    /**
     * Makes the payment schedule match the contract: first payment on the start date,
     * then every 1 / 3 / 6 / 12 months until the end date.
     * Each date is counted from the START date (31 Jan -> 28 Feb -> 31 Mar, it does not "drift").
     * Payments that are already paid, or that the landlord changed by hand, are kept as they are.
     * The other ones (automatic and not due yet) follow the new contract details.
     */
    public void rebuildSchedule(Contract contract) {
        List<LocalDate> dueDates = new ArrayList<>();
        int number = 0;
        LocalDate due = contract.getStartDate();
        while (due.isBefore(contract.getEndDate())) {
            dueDates.add(due);
            number++;
            due = contract.getStartDate().plusMonths((long) number * contract.getMonthsPerPayment());
        }

        contract.getPayments().removeIf(p -> isFree(p) && !dueDates.contains(p.getDueDate()));

        for (int i = 0; i < dueDates.size(); i++) {
            LocalDate date = dueDates.get(i);
            LocalDate next = i + 1 < dueDates.size() ? dueDates.get(i + 1) : contract.getEndDate().plusDays(1);
            // A postponed payment keeps the place of its period, so no second payment is made for it
            Payment payment = findInPeriod(contract, date, next);
            if (payment == null) {
                contract.getPayments().add(new Payment(contract, date, contract.getInstallmentAmount()));
            } else if (isFree(payment)) {
                payment.setAmountDue(contract.getInstallmentAmount());
            }
        }
    }

    /** After a contract is terminated: unpaid payments after that date are not needed. */
    public void removeUnpaidAfter(Contract contract, LocalDate date) {
        contract.getPayments().removeIf(p -> !p.isPaid() && p.getDueDate().isAfter(date));
    }

    // ===================== EDIT A PAYMENT =====================

    /**
     * Saves what the landlord chose for one payment.
     * paidDate, amountPaid and method are used only when the state is "Paid".
     */
    public void update(Long id, String state, LocalDate dueDate, BigDecimal amountDue,
                       LocalDate paidDate, BigDecimal amountPaid, String method) {
        Payment payment = findById(id);
        check(payment != null, "error.notFound");
        check(STATES.contains(state), "error.state");
        check(dueDate != null, "error.dates");
        check(amountDue != null && amountDue.signum() > 0, "error.amount");
        Payment sameDate = findByDate(payment.getContract(), dueDate);
        check(sameDate == null || sameDate == payment, "error.dueDateUsed");
        if (Payment.POSTPONED.equals(state)) {
            check(dueDate.isAfter(LocalDate.now()), "error.postponeDate");
        }

        if (Payment.PAID.equals(state)) {
            check(paidDate != null, "error.payDate");
            check(!paidDate.isAfter(LocalDate.now()), "error.futureDate");
            check(amountPaid != null && amountPaid.signum() > 0, "error.amount");
            check(METHODS.contains(method), "error.method");
            payment.setPaidDate(paidDate);
            payment.setAmountPaid(amountPaid);
            payment.setMethod(method);
        } else {
            payment.setPaidDate(null);
            payment.setAmountPaid(null);
            payment.setMethod(null);
        }
        payment.setState(state);
        payment.setDueDate(dueDate);
        payment.setAmountDue(amountDue);
    }

    // ===================== HELPERS =====================

    /** Automatic and not due yet: the contract can still change it. */
    private boolean isFree(Payment payment) {
        return Payment.AUTO.equals(payment.getState()) && !payment.isDue();
    }

    /** A payment with a due date from "from" (included) to "to" (not included). */
    private Payment findInPeriod(Contract contract, LocalDate from, LocalDate to) {
        for (Payment payment : contract.getPayments()) {
            if (!payment.getDueDate().isBefore(from) && payment.getDueDate().isBefore(to)) return payment;
        }
        return null;
    }

    private Payment findByDate(Contract contract, LocalDate dueDate) {
        for (Payment payment : contract.getPayments()) {
            if (payment.getDueDate().equals(dueDate)) return payment;
        }
        return null;
    }

    private void check(boolean condition, String message) {
        if (!condition) throw new IllegalArgumentException(message);
    }
}
