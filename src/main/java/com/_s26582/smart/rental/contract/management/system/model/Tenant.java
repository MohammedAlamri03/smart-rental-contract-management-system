package com._s26582.smart.rental.contract.management.system.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * A tenant (table "tenants"). Tenants do not log in: the landlord adds them
 * when renting out a unit. The link tenant <-> unit is the contract.
 */
@Entity
@Table(name = "tenants")
public class Tenant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "landlord_id")
    private Landlord landlord;

    @Column(name = "full_name", nullable = false, length = 80)
    private String fullName;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(length = 100)
    private String email;

    @Column(name = "id_number", length = 30)
    private String idNumber;

    @OneToMany(mappedBy = "tenant")
    @OrderBy("startDate DESC")
    private List<Contract> contracts = new ArrayList<>();

    public Tenant() {
    }

    public Tenant(String fullName, String phone, String email, String idNumber) {
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.idNumber = idNumber;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Landlord getLandlord() { return landlord; }
    public void setLandlord(Landlord landlord) { this.landlord = landlord; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String idNumber) { this.idNumber = idNumber; }

    public List<Contract> getContracts() { return contracts; }
}
