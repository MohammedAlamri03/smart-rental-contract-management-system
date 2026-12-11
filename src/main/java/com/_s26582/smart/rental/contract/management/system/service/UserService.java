package com._s26582.smart.rental.contract.management.system.service;

import com._s26582.smart.rental.contract.management.system.config.CurrentUser;
import com._s26582.smart.rental.contract.management.system.model.Landlord;
import com._s26582.smart.rental.contract.management.system.repository.LandlordRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Landlord accounts, saved in PostgreSQL (table "landlords").
 *
 * Spring Security calls loadUserByUsername() when someone logs in:
 * it reads the saved password hash from the database and checks the typed password.
 */
@Service
@Transactional
public class UserService implements UserDetailsService {

    private final LandlordRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UserService(LandlordRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    // ==================== LOGIN ====================

    /** Used by Spring Security at login. */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Landlord landlord = findByUsername(username);
        if (landlord == null) throw new UsernameNotFoundException(username);
        return User.withUsername(landlord.getUsername())
                .password(landlord.getPasswordHash())
                .roles("LANDLORD")
                .build();
    }

    public Landlord findByUsername(String username) {
        if (username == null) return null;
        return repository.findByUsernameIgnoreCase(username.trim()).orElse(null);
    }

    /** The logged-in landlord, or null for a visitor. */
    public Landlord current() {
        return findByUsername(CurrentUser.username());
    }

    // ==================== CREATE ACCOUNT ====================

    /** Checks the form, then saves the new account. The password is saved as a BCrypt hash. */
    public void register(String username, String email, String phone, String password, String confirm) {
        username = clean(username).toLowerCase();
        email = clean(email).toLowerCase();
        phone = clean(phone);

        check(username.matches("[a-z0-9_.]{3,30}"), "error.username");
        check(!repository.existsByUsernameIgnoreCase(username), "error.usernameUsed");
        check(isEmail(email), "error.email");
        check(!repository.existsByEmailIgnoreCase(email), "error.emailUsed");
        check(isPhone(phone), "error.phoneInvalid");
        check(password != null && password.length() >= 6, "error.passwordShort");
        check(password.equals(confirm), "error.passwordMatch");

        repository.save(new Landlord(username, email, phone, passwordEncoder.encode(password)));
    }

    // ==================== SETTINGS ====================

    public void saveProfile(String fullName, String email, String phone) {
        Landlord me = current();
        email = clean(email).toLowerCase();
        phone = clean(phone);
        check(me != null, "error.notFound");
        check(isEmail(email), "error.email");
        check(email.equalsIgnoreCase(me.getEmail()) || !repository.existsByEmailIgnoreCase(email), "error.emailUsed");
        check(isPhone(phone), "error.phoneInvalid");

        me.setFullName(clean(fullName));
        me.setEmail(email);
        me.setPhone(phone);
        repository.save(me);           // UPDATE landlords SET ... WHERE id = ...
    }

    public void saveReminders(int dueSoonDays, int overdueAfterDays, int contractEndDays) {
        Landlord me = current();
        check(me != null, "error.notFound");
        check(dueSoonDays >= 1 && dueSoonDays <= 60, "error.dueSoonRange");
        check(overdueAfterDays >= 0 && overdueAfterDays <= 30, "error.overdueRange");
        check(contractEndDays >= 7 && contractEndDays <= 180, "error.endRange");
        me.setDueSoonDays(dueSoonDays);
        me.setOverdueAfterDays(overdueAfterDays);
        me.setContractEndDays(contractEndDays);
        repository.save(me);
    }

    /** Change password: the current password must be correct. */
    public void changePassword(String currentPassword, String newPassword, String confirm) {
        Landlord me = current();
        check(me != null, "error.notFound");
        check(currentPassword != null && passwordEncoder.matches(currentPassword, me.getPasswordHash()), "error.passwordWrong");
        check(newPassword != null && newPassword.length() >= 6, "error.passwordShort");
        check(newPassword.equals(confirm), "error.passwordMatch");
        me.setPasswordHash(passwordEncoder.encode(newPassword));
        repository.save(me);
    }

    // ==================== HELPERS ====================

    private boolean isEmail(String email) {
        return email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    }

    /** Digits, spaces and an optional + at the start, 7 to 20 characters. Example: +968 9123 4567 */
    private boolean isPhone(String phone) {
        return phone.matches("\\+?[0-9 ]{7,20}");
    }

    private String clean(String text) {
        return text == null ? "" : text.trim();
    }

    private void check(boolean condition, String message) {
        if (!condition) throw new IllegalArgumentException(message);
    }
}
