package com._s26582.smart.rental.contract.management.system.controller;

import com._s26582.smart.rental.contract.management.system.config.Messages;
import com._s26582.smart.rental.contract.management.system.service.SettingsService;
import com._s26582.smart.rental.contract.management.system.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Settings: the landlord's profile, the reminder periods and the language.
 *   GET  /settings
 *   POST /settings             save the profile
 *   POST /settings/reminders   save the reminder periods
 *   POST /settings/password    change the password
 */
@Controller
@RequestMapping("/settings")
public class SettingsController {

    private final SettingsService settingsService;
    private final UserService userService;
    private final Messages messages;

    public SettingsController(SettingsService settingsService, UserService userService, Messages messages) {
        this.settingsService = settingsService;
        this.userService = userService;
        this.messages = messages;
    }

    @PostMapping("/password")
    public String changePassword(@RequestParam String currentPassword, @RequestParam String newPassword,
                                 @RequestParam String confirm, RedirectAttributes flash) {
        try {
            userService.changePassword(currentPassword, newPassword, confirm);
            flash.addFlashAttribute("message", messages.get("flash.passwordChanged"));
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("message", messages.get(e.getMessage()));
        }
        return "redirect:/settings";
    }

    @GetMapping
    public String settings() {
        return "settings";      // ${landlord} is added to every page by GlobalModelAdvice
    }

    @PostMapping
    public String save(@RequestParam String fullName, @RequestParam(required = false) String email,
                       @RequestParam(required = false) String phone, RedirectAttributes flash) {
        try {
            settingsService.saveProfile(fullName, email, phone);
            flash.addFlashAttribute("message", messages.get("flash.saved"));
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("message", messages.get(e.getMessage()));
        }
        return "redirect:/settings";
    }

    @PostMapping("/reminders")
    public String saveReminders(@RequestParam(defaultValue = "7") int dueSoonDays,
                                @RequestParam(defaultValue = "0") int overdueAfterDays,
                                @RequestParam(defaultValue = "30") int contractEndDays,
                                RedirectAttributes flash) {
        try {
            settingsService.saveReminders(dueSoonDays, overdueAfterDays, contractEndDays);
            flash.addFlashAttribute("message", messages.get("flash.saved"));
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("message", messages.get(e.getMessage()));
        }
        return "redirect:/settings";
    }
}
