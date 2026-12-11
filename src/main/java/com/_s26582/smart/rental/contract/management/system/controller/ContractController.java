package com._s26582.smart.rental.contract.management.system.controller;

import com._s26582.smart.rental.contract.management.system.config.Messages;
import com._s26582.smart.rental.contract.management.system.model.Contract;
import com._s26582.smart.rental.contract.management.system.model.ContractForm;
import com._s26582.smart.rental.contract.management.system.service.ContractService;
import com._s26582.smart.rental.contract.management.system.service.PaymentService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * One rental (contract) page: tenant, rent, period, document and payments.
 * It is opened from a unit on the property page.
 *
 *   GET  /contracts/{id}             the page
 *   GET  /contracts/{id}/document    open the uploaded file
 *   POST /contracts/save             edit or renew
 *   POST /contracts/{id}/terminate   end the contract today
 *   POST /contracts/{id}/reopen      cancel the end (the contract runs again)
 *   POST /contracts/{id}/delete      delete (only without payments)
 */
@Controller
@RequestMapping("/contracts")
public class ContractController {

    private final ContractService contractService;
    private final PaymentService paymentService;
    private final Messages messages;

    public ContractController(ContractService contractService, PaymentService paymentService, Messages messages) {
        this.contractService = contractService;
        this.paymentService = paymentService;
        this.messages = messages;
    }

    /** There is no separate contracts list: rentals are found from the properties. */
    @GetMapping
    public String list() {
        return "redirect:/properties";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        Contract contract = contractService.findById(id);
        if (contract == null) return "redirect:/properties";

        model.addAttribute("contract", contract);
        model.addAttribute("payments", paymentService.findByContract(contract));
        model.addAttribute("history", contractService.findByTenant(contract.getTenant()));   // the tenant's rentals
        model.addAttribute("methods", PaymentService.METHODS);
        model.addAttribute("frequencies", Contract.FREQUENCIES);
        return "contract";
    }

    @GetMapping("/{id}/document")
    public ResponseEntity<Resource> document(@PathVariable Long id) {
        Contract contract = contractService.findById(id);
        if (contract == null || !contract.isHasDocument()) return ResponseEntity.notFound().build();

        Path path = contractService.getDocumentPath(contract);
        if (!Files.exists(path)) return ResponseEntity.notFound().build();

        MediaType type = MediaTypeFactory.getMediaType(contract.getDocumentName()).orElse(MediaType.APPLICATION_OCTET_STREAM);
        return ResponseEntity.ok()
                .contentType(type)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + contract.getDocumentName() + "\"")
                .body(new FileSystemResource(path));
    }

    /** Edit (id filled) or renew (renewFromId filled). */
    @PostMapping("/save")
    public String save(@ModelAttribute ContractForm form,
                       @RequestParam(value = "document", required = false) MultipartFile document,
                       RedirectAttributes flash) {
        try {
            contractService.checkDocument(document);
            Contract contract = contractService.save(form);
            contractService.saveDocument(contract, document);
            flash.addFlashAttribute("message", messages.get(form.getRenewFromId() != null ? "flash.renewed" : "flash.saved"));
            return "redirect:/contracts/" + contract.getId();
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("message", messages.get(e.getMessage()));
        } catch (IOException e) {
            flash.addFlashAttribute("message", messages.get("error.upload"));
        }
        Long back = form.getId() != null ? form.getId() : form.getRenewFromId();
        return back != null ? "redirect:/contracts/" + back : "redirect:/properties";
    }

    @PostMapping("/{id}/terminate")
    public String terminate(@PathVariable Long id, RedirectAttributes flash) {
        try {
            contractService.terminate(id);
            flash.addFlashAttribute("message", messages.get("flash.terminated"));
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("message", messages.get(e.getMessage()));
        }
        return "redirect:/contracts/" + id;
    }

    @PostMapping("/{id}/reopen")
    public String reopen(@PathVariable Long id, RedirectAttributes flash) {
        try {
            contractService.reopen(id);
            flash.addFlashAttribute("message", messages.get("flash.reopened"));
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("message", messages.get(e.getMessage()));
        }
        return "redirect:/contracts/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes flash) {
        try {
            Contract contract = contractService.findById(id);
            Long propertyId = contract == null ? null : contract.getProperty().getId();
            contractService.delete(id);
            flash.addFlashAttribute("message", messages.get("flash.deleted"));
            return propertyId == null ? "redirect:/properties" : "redirect:/properties/" + propertyId;
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("message", messages.get(e.getMessage()));
            return "redirect:/contracts/" + id;
        }
    }
}
