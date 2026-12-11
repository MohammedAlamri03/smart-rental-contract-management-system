package com._s26582.smart.rental.contract.management.system.controller;

import com._s26582.smart.rental.contract.management.system.config.Messages;
import com._s26582.smart.rental.contract.management.system.model.*;
import com._s26582.smart.rental.contract.management.system.service.ContractService;
import com._s26582.smart.rental.contract.management.system.service.PropertyService;
import com._s26582.smart.rental.contract.management.system.service.TenantService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.LocalDate;

/**
 * "Rent out a unit": ONE form that creates the tenant + the contract + the payment schedule.
 *   GET  /rent?unitId=5     the form (unit already chosen)
 *   POST /rent              save everything
 */
@Controller
@RequestMapping("/rent")
public class RentalController {

    private final PropertyService propertyService;
    private final TenantService tenantService;
    private final ContractService contractService;
    private final Messages messages;

    public RentalController(PropertyService propertyService, TenantService tenantService,
                            ContractService contractService, Messages messages) {
        this.propertyService = propertyService;
        this.tenantService = tenantService;
        this.contractService = contractService;
        this.messages = messages;
    }

    @GetMapping
    public String form(@RequestParam(required = false) Long unitId, @RequestParam(required = false) Long tenantId, Model model) {
        RentalForm form = new RentalForm();
        form.setStartDate(LocalDate.now());
        form.setEndDate(LocalDate.now().plusYears(1).minusDays(1));     // one year by default

        Unit unit = unitId == null ? null : propertyService.findUnit(unitId);
        if (unit != null) {
            form.setUnitId(unit.getId());
            form.setMonthlyRent(unit.getMonthlyRent());
        }
        if (tenantId != null) {
            form.setTenantMode("existing");
            form.setTenantId(tenantId);
        }
        return showForm(form, model);
    }

    @PostMapping
    public String rentOut(@ModelAttribute("form") RentalForm form,
                          @RequestParam(value = "document", required = false) MultipartFile document,
                          Model model, RedirectAttributes flash) {
        try {
            // 1. Check everything first, so nothing is saved when something is wrong
            contractService.checkDocument(document);
            ContractForm contractForm = form.toContractForm();
            contractService.checkContractDetails(contractForm);

            // 2. The tenant: new or existing
            Tenant tenant;
            if (form.isNewTenant()) {
                tenant = tenantService.save(new Tenant(form.getFullName(), form.getPhone(), form.getEmail(), form.getIdNumber()));
            } else {
                tenant = form.getTenantId() == null ? null : tenantService.findById(form.getTenantId()).orElse(null);
                if (tenant == null) throw new IllegalArgumentException("error.tenant");
            }

            // 3. The contract (+ payment schedule) and the file
            contractForm.setTenantId(tenant.getId());
            Contract contract = contractService.save(contractForm);
            contractService.saveDocument(contract, document);

            flash.addFlashAttribute("message", messages.get("flash.rented", contract.getUnitLabel(), tenant.getFullName()));
            return "redirect:/contracts/" + contract.getId();
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", messages.get(e.getMessage()));
            return showForm(form, model);
        } catch (IOException e) {
            flash.addFlashAttribute("message", messages.get("error.upload"));
            return "redirect:/properties";
        }
    }

    private String showForm(RentalForm form, Model model) {
        model.addAttribute("form", form);
        model.addAttribute("properties", propertyService.findAll());
        model.addAttribute("tenants", tenantService.findAll());
        model.addAttribute("frequencies", Contract.FREQUENCIES);
        return "rent";
    }
}
