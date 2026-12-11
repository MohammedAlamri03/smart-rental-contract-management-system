package com._s26582.smart.rental.contract.management.system.controller;

import com._s26582.smart.rental.contract.management.system.config.Messages;
import com._s26582.smart.rental.contract.management.system.model.Expense;
import com._s26582.smart.rental.contract.management.system.model.Property;
import com._s26582.smart.rental.contract.management.system.service.*;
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
 * Reports: income, expenses and net income for a period (and a property), plus the expenses list.
 *   GET  /reports?from=...&to=...&propertyId=...
 *   POST /reports/expenses/save   add or edit an expense
 *   POST /reports/expenses/{id}/delete
 */
@Controller
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reportService;
    private final ExpenseService expenseService;
    private final PropertyService propertyService;
    private final Messages messages;

    public ReportController(ReportService reportService, ExpenseService expenseService, PropertyService propertyService,
                            Messages messages) {
        this.reportService = reportService;
        this.expenseService = expenseService;
        this.propertyService = propertyService;
        this.messages = messages;
    }

    @GetMapping
    public String report(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                         @RequestParam(required = false) Long propertyId,
                         Model model) {
        if (to == null) to = LocalDate.now();                       // default: this year until today
        if (from == null) from = LocalDate.now().withDayOfYear(1);
        if (from.isAfter(to)) from = to;
        Property property = propertyId == null ? null : propertyService.findById(propertyId).orElse(null);

        BigDecimal income = reportService.income(from, to, property);
        BigDecimal expenses = reportService.expenses(from, to, property);

        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("propertyId", propertyId);
        model.addAttribute("properties", propertyService.findAll());
        model.addAttribute("income", income);
        model.addAttribute("expenses", expenses);
        model.addAttribute("net", income.subtract(expenses));
        model.addAttribute("propertyRows", reportService.propertyRows(from, to));

        List<Expense> list = new ArrayList<>();
        for (Expense e : expenseService.findAll()) {
            boolean inPeriod = !e.getDate().isBefore(from) && !e.getDate().isAfter(to);
            if (inPeriod && (property == null || e.getProperty().getId().equals(property.getId()))) list.add(e);
        }
        model.addAttribute("expenseList", list);
        model.addAttribute("categories", ExpenseService.CATEGORIES);
        return "reports";
    }

    @PostMapping("/expenses/save")
    public String saveExpense(@RequestParam(required = false) Long id, @RequestParam(required = false) Long propertyId, @RequestParam(required = false) String category,
                             @RequestParam(required = false) String description, @RequestParam(required = false) BigDecimal amount,
                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                             RedirectAttributes flash) {
        try {
            expenseService.save(id, propertyId, category, description, amount, date);
            flash.addFlashAttribute("message", messages.get("flash.saved"));
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("message", messages.get(e.getMessage()));
        }
        return "redirect:/reports";
    }

    @PostMapping("/expenses/{id}/delete")
    public String deleteExpense(@PathVariable Long id, RedirectAttributes flash) {
        expenseService.delete(id);
        flash.addFlashAttribute("message", messages.get("flash.deleted"));
        return "redirect:/reports";
    }
}
