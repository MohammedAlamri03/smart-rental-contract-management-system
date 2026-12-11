package com._s26582.smart.rental.contract.management.system.controller;

import com._s26582.smart.rental.contract.management.system.config.CurrentUser;
import com._s26582.smart.rental.contract.management.system.config.Messages;
import com._s26582.smart.rental.contract.management.system.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Login and register pages.
 *   GET  /login      the login form (the POST is handled by Spring Security itself)
 *   GET  /register   create an account
 *   POST /register
 * Log out is POST /logout, also handled by Spring Security (see SecurityConfig).
 */
@Controller
public class AuthController {

    private final UserService userService;
    private final Messages messages;

    public AuthController(UserService userService, Messages messages) {
        this.userService = userService;
        this.messages = messages;
    }

    @GetMapping("/login")
    public String login() {
        if (CurrentUser.username() != null) return "redirect:/";   // already logged in
        return "login";
    }

    @GetMapping("/register")
    public String registerForm() {
        if (CurrentUser.username() != null) return "redirect:/";
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username, @RequestParam String email, @RequestParam String phone,
                           @RequestParam String password, @RequestParam String confirm,
                           Model model, RedirectAttributes flash) {
        try {
            userService.register(username, email, phone, password, confirm);     // saved in PostgreSQL
            flash.addFlashAttribute("message", messages.get("flash.registered"));
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", messages.get(e.getMessage()));
            model.addAttribute("username", username);     // keep what was typed (not the password)
            model.addAttribute("email", email);
            model.addAttribute("phone", phone);
            return "register";
        }
    }
}
