package com._s26582.smart.rental.contract.management.system.model;

import jakarta.persistence.*;

/**
 * A landlord ACCOUNT, saved in PostgreSQL in the table "landlords".
 *
 *   @Entity  = this class is a table
 *   @Id      = the primary key (1, 2, 3 ... created by the database)
 *   @Column  = a column (unique = no two rows can have the same value)
 *
 * The password is NEVER saved as text: only its BCrypt hash.
 */
@Entity
@Table(name = "landlords")
public class Landlord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String username;          // used to log in

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(name = "full_name", length = 80)
    private String fullName;          // shown on the pages (can be changed in Settings)

    // ----- Reminders (in days) -----
    @Column(name = "due_soon_days", nullable = false)
    private int dueSoonDays = 7;          // remind me X days BEFORE a payment is due

    @Column(name = "overdue_after_days", nullable = false)
    private int overdueAfterDays = 0;     // remind me when a payment is X days LATE (0 = from the first day)

    @Column(name = "contract_end_days", nullable = false)
    private int contractEndDays = 30;     // remind me X days BEFORE a contract ends

    /** JPA needs an empty constructor. */
    public Landlord() {
    }

    public Landlord(String username, String email, String phone, String passwordHash) {
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.passwordHash = passwordHash;
        this.fullName = username;     // until the landlord writes a name in Settings
    }

    // ===== Getters and setters =====

    public Long getId() { return id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public int getDueSoonDays() { return dueSoonDays; }
    public void setDueSoonDays(int dueSoonDays) { this.dueSoonDays = dueSoonDays; }

    public int getOverdueAfterDays() { return overdueAfterDays; }
    public void setOverdueAfterDays(int overdueAfterDays) { this.overdueAfterDays = overdueAfterDays; }

    public int getContractEndDays() { return contractEndDays; }
    public void setContractEndDays(int contractEndDays) { this.contractEndDays = contractEndDays; }
}
