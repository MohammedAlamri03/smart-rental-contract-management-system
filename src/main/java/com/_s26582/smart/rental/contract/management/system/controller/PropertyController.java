package com._s26582.smart.rental.contract.management.system.controller;

import com._s26582.smart.rental.contract.management.system.config.Messages;
import com._s26582.smart.rental.contract.management.system.model.Contract;
import com._s26582.smart.rental.contract.management.system.model.Property;
import com._s26582.smart.rental.contract.management.system.model.Unit;
import com._s26582.smart.rental.contract.management.system.service.ContractService;
import com._s26582.smart.rental.contract.management.system.service.PropertyService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Properties (the main part of the website):
 *   GET  /properties                     list + search (name, area or tenant name)
 *   GET  /properties/{id}                one property with its units: who rents each unit, rent, end date
 *   GET  /properties/{id}/photo          the property photo (used in <img src="...">)
 *   POST /properties/save                add or edit a property (with an optional photo)
 *   POST /properties/{id}/delete
 *   POST /properties/{id}/units/save     add or edit a unit (buildings)
 *   POST /properties/{id}/units/{unitId}/delete
 */
@Controller
@RequestMapping("/properties")
public class PropertyController {

    private final PropertyService propertyService;
    private final ContractService contractService;
    private final Messages messages;

    public PropertyController(PropertyService propertyService, ContractService contractService,
                              Messages messages) {
        this.propertyService = propertyService;
        this.contractService = contractService;
        this.messages = messages;
    }

    // ==================== PAGES ====================

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        List<Property> result = new ArrayList<>();
        for (Property p : propertyService.findAll()) {
            if (matchesSearch(p, q)) result.add(p);
        }
        model.addAttribute("properties", result);
        model.addAttribute("q", q);
        model.addAttribute("singleTypes", PropertyService.TYPES.subList(1, PropertyService.TYPES.size()));
        return "properties";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        Property property = propertyService.findById(id).orElse(null);
        if (property == null) return "redirect:/properties";

        // For each unit: the contract running today (null = vacant)
        Map<Long, Contract> current = new HashMap<>();
        for (Unit unit : property.getUnits()) {
            current.put(unit.getId(), contractService.findCurrentContract(unit));
        }

        model.addAttribute("property", property);
        model.addAttribute("currentContracts", current);
        model.addAttribute("unitTypes", PropertyService.UNIT_TYPES);
        model.addAttribute("singleTypes", PropertyService.TYPES.subList(1, PropertyService.TYPES.size()));
        return "property";
    }

    // ==================== PROPERTY ====================

    /** "monthlyRent" is only sent for single properties (a building's rent is set per unit). */
    @PostMapping("/save")
    public String save(Property property, @RequestParam(required = false) BigDecimal monthlyRent,
                       @RequestParam(value = "photo", required = false) MultipartFile photo,
                       RedirectAttributes flash) {
        try {
            propertyService.checkPhoto(photo);                     // wrong file type -> stop before saving
            Property saved = propertyService.saveProperty(property, monthlyRent);
            propertyService.savePhoto(saved, photo);
            flash.addFlashAttribute("message", messages.get("flash.saved"));
            return "redirect:/properties/" + saved.getId();
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("message", messages.get(e.getMessage()));
        } catch (IOException e) {
            flash.addFlashAttribute("message", messages.get("error.upload"));
        }
        return property.getId() != null ? "redirect:/properties/" + property.getId() : "redirect:/properties";
    }

    /** Sends the photo file to the browser. */
    @GetMapping("/{id}/photo")
    public ResponseEntity<Resource> photo(@PathVariable Long id) {
        Property property = propertyService.findById(id).orElse(null);
        if (property == null || !property.isHasPhoto()) return ResponseEntity.notFound().build();

        Path path = PropertyService.PHOTO_FOLDER.resolve(property.getPhotoFile());
        if (!Files.exists(path)) return ResponseEntity.notFound().build();

        MediaType type = MediaTypeFactory.getMediaType(property.getPhotoFile()).orElse(MediaType.IMAGE_JPEG);
        return ResponseEntity.ok().contentType(type).body(new FileSystemResource(path));
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes flash) {
        try {
            Property property = propertyService.findById(id).orElse(null);
            if (property != null && contractService.hasContracts(property)) {
                throw new IllegalArgumentException("error.propertyHasContracts");
            }
            propertyService.deleteProperty(id);
            flash.addFlashAttribute("message", messages.get("flash.deleted"));
            return "redirect:/properties";
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("message", messages.get(e.getMessage()));
            return "redirect:/properties/" + id;
        }
    }

    // ==================== UNITS ====================

    @PostMapping("/{id}/units/save")
    public String saveUnit(@PathVariable Long id, Unit unit, RedirectAttributes flash) {
        try {
            propertyService.saveUnit(id, unit);
            flash.addFlashAttribute("message", messages.get("flash.saved"));
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("message", messages.get(e.getMessage()));
        }
        return "redirect:/properties/" + id;
    }

    @PostMapping("/{id}/units/{unitId}/delete")
    public String deleteUnit(@PathVariable Long id, @PathVariable Long unitId, RedirectAttributes flash) {
        try {
            Unit unit = propertyService.findUnit(unitId);
            if (unit != null && contractService.hasContracts(unit)) {
                throw new IllegalArgumentException("error.unitHasContracts");
            }
            propertyService.deleteUnit(id, unitId);
            flash.addFlashAttribute("message", messages.get("flash.deleted"));
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("message", messages.get(e.getMessage()));
        }
        return "redirect:/properties/" + id;
    }

    // ==================== HELPERS ====================

    /** Search in the property name, address, city and the names of its current tenants. */
    private boolean matchesSearch(Property p, String q) {
        if (q == null || q.trim().isEmpty()) return true;
        String text = (p.getName() + " " + p.getAddress() + " " + p.getCity()).toLowerCase();
        for (Unit unit : p.getUnits()) {
            Contract c = contractService.findCurrentContract(unit);
            if (c != null) text += " " + c.getTenant().getFullName().toLowerCase();
        }
        return text.contains(q.trim().toLowerCase());
    }
}
