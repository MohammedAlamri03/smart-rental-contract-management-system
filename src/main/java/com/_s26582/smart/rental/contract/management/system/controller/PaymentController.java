package com._s26582.smart.rental.contract.management.system.controller;

import com._s26582.smart.rental.contract.management.system.config.Messages;
import com._s26582.smart.rental.contract.management.system.model.Payment;
import com._s26582.smart.rental.contract.management.system.service.PaymentService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Payments:
 *   GET  /payments?status=  all payments (or only late / pending / paid), with totals
 *   POST /payments/save     edit a payment (paid / late / postponed / automatic, amount, dates)
 */
@Controller
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final Messages messages;

    public PaymentController(PaymentService paymentService, Messages messages) {
        this.paymentService = paymentService;
        this.messages = messages;
    }

    /** status = all, Overdue, Pending, Postponed or Paid (the filter links on the page). */
    @GetMapping
    public String list(@RequestParam(defaultValue = "all") String status, Model model) {
        BigDecimal collected = BigDecimal.ZERO, pending = BigDecimal.ZERO, overdue = BigDecimal.ZERO;
        LocalDate monthStart = LocalDate.now().withDayOfMonth(1);
        List<Payment> list = new ArrayList<>();

        for (Payment p : paymentService.findAll()) {
            if (p.isPaid() && !p.getReceivedDate().isBefore(monthStart)) collected = collected.add(p.getReceivedAmount());
            if (!p.isPaid() && !p.isOverdue()) pending = pending.add(p.getAmountDue());
            if (p.isOverdue()) overdue = overdue.add(p.getAmountDue());
            if (status.equals("all") || p.getStatus().equals(status)) list.add(p);
        }

        model.addAttribute("payments", list);
        model.addAttribute("status", status);
        model.addAttribute("methods", PaymentService.METHODS);
        model.addAttribute("collected", collected);
        model.addAttribute("pending", pending);
        model.addAttribute("overdue", overdue);
        return "payments";
    }

    /** Edit one payment. "back" = the page to return to (payments list or a contract page). */
    @PostMapping("/save")
    public String save(@RequestParam Long id,
                       @RequestParam(defaultValue = "Auto") String state,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
                       @RequestParam(required = false) BigDecimal amountDue,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate paidDate,
                       @RequestParam(required = false) BigDecimal amountPaid,
                       @RequestParam(required = false) String method,
                       @RequestParam(defaultValue = "/payments") String back,
                       RedirectAttributes flash) {
        try {
            paymentService.update(id, state, dueDate, amountDue, paidDate, amountPaid, method);
            flash.addFlashAttribute("message", messages.get("flash.saved"));
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("message", messages.get(e.getMessage()));
        }
        boolean safe = back.startsWith("/") && !back.startsWith("//");   // only our own pages
        return "redirect:" + (safe ? back : "/payments");
    }
}
