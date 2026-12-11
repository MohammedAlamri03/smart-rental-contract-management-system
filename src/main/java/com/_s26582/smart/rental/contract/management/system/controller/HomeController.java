package com._s26582.smart.rental.contract.management.system.controller;

import com._s26582.smart.rental.contract.management.system.config.CurrentUser;
import com._s26582.smart.rental.contract.management.system.service.HomeService;
import com._s26582.smart.rental.contract.management.system.service.NotificationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Home page: key numbers and "Needs attention" (the reminders).
 */
@Controller
public class HomeController {

    private final HomeService homeService;
    private final NotificationService notificationService;

    public HomeController(HomeService homeService, NotificationService notificationService) {
        this.homeService = homeService;
        this.notificationService = notificationService;
    }

    @GetMapping("/")
    public String home(Model model) {
        // A visitor (not logged in) sees the public welcome page, without any data
        if (CurrentUser.username() == null) return "welcome";

        model.addAttribute("home", homeService);                       // numbers: ${home.propertyCount} ...
        model.addAttribute("reminders", notificationService.findAll());
        model.addAttribute("endingCount", notificationService.countEnding());
        return "home";
    }
}
