package com._s26582.smart.rental.contract.management.system.service;

import com._s26582.smart.rental.contract.management.system.model.Landlord;
import org.springframework.stereotype.Service;

/**
 * The profile and reminder settings of the LOGGED-IN landlord
 * (saved in the "landlords" table by UserService).
 */
@Service
public class SettingsService {

    private final UserService userService;

    public SettingsService(UserService userService) {
        this.userService = userService;
    }

    /** The logged-in landlord, or null for a visitor. */
    public Landlord getLandlord() {
        return userService.current();
    }

    public void saveProfile(String fullName, String email, String phone) {
        userService.saveProfile(fullName, email, phone);
    }

    public void saveReminders(int dueSoonDays, int overdueAfterDays, int contractEndDays) {
        userService.saveReminders(dueSoonDays, overdueAfterDays, contractEndDays);
    }
}
