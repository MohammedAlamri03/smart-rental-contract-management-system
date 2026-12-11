package com._s26582.smart.rental.contract.management.system.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * One rentable unit (table "units"): an apartment or a shop in a building,
 * or the single unit of a villa / house / apartment / shop.
 * A unit is occupied when one of its contracts is running today.
 */
@Entity
@Table(name = "units")
public class Unit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "property_id")
    private Property property;

    @Column(name = "unit_number", nullable = false, length = 80)
    private String unitNumber;

    @Column(nullable = false, length = 20)
    private String type;

    @Column(length = 20)
    private String floor;

    @Column(name = "monthly_rent", nullable = false, precision = 10, scale = 3)
    private BigDecimal monthlyRent;

    @OneToMany(mappedBy = "unit")
    @OrderBy("startDate DESC")
    private List<Contract> contracts = new ArrayList<>();

    public Unit() {
    }

    public Unit(String unitNumber, String type, String floor, BigDecimal monthlyRent) {
        this.unitNumber = unitNumber;
        this.type = type;
        this.floor = floor;
        this.monthlyRent = monthlyRent;
    }

    /** The contract running today, or null. */
    public Contract getCurrentContract() {
        for (Contract contract : contracts) {
            if (contract.isCurrent()) return contract;
        }
        return null;
    }

    public boolean isOccupied() {
        return getCurrentContract() != null;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Property getProperty() { return property; }
    public void setProperty(Property property) { this.property = property; }

    public String getUnitNumber() { return unitNumber; }
    public void setUnitNumber(String unitNumber) { this.unitNumber = unitNumber; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getFloor() { return floor; }
    public void setFloor(String floor) { this.floor = floor; }

    public BigDecimal getMonthlyRent() { return monthlyRent; }
    public void setMonthlyRent(BigDecimal monthlyRent) { this.monthlyRent = monthlyRent; }

    public List<Contract> getContracts() { return contracts; }
}
