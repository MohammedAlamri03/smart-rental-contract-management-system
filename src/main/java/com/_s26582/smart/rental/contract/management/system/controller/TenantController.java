package com._s26582.smart.rental.contract.management.system.controller;

import com._s26582.smart.rental.contract.management.system.config.Messages;
import com._s26582.smart.rental.contract.management.system.model.Tenant;
import com._s26582.smart.rental.contract.management.system.service.TenantService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Tenants are created when a unit is rented out (RentalController).
 * Their details are shown on the rental (contract) page, where they can be edited:
 *   POST /tenants/save   edit a tenant, then go back to the contract page
 */
@Controller
@RequestMapping("/tenants")
public class TenantController {

    private final TenantService tenantService;
    private final Messages messages;

    public TenantController(TenantService tenantService, Messages messages) {
        this.tenantService = tenantService;
        this.messages = messages;
    }

    @PostMapping("/save")
    public String save(Tenant tenant, @RequestParam Long contractId, RedirectAttributes flash) {
        try {
            tenantService.save(tenant);
            flash.addFlashAttribute("message", messages.get("flash.saved"));
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("message", messages.get(e.getMessage()));
        }
        return "redirect:/contracts/" + contractId;
    }
}
