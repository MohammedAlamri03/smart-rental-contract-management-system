package com._s26582.smart.rental.contract.management.system.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * A property owned by a landlord (table "properties").
 *
 * - Building: has many units (apartments and shops).
 * - Single property (Apartment, Villa, House, Shop): has exactly one unit.
 * The rent is saved on the units; totals are calculated from them.
 */
@Entity
@Table(name = "properties")
public class Property {

    public static final String BUILDING = "Building";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "landlord_id")
    private Landlord landlord;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(nullable = false, length = 20)
    private String type;

    @Column(nullable = false, length = 120)
    private String address;

    @Column(nullable = false, length = 60)
    private String city;

    @Column(length = 500)
    private String description;

    @Column(name = "photo_file", length = 150)
    private String photoFile;

    @OneToMany(mappedBy = "property", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<Unit> units = new ArrayList<>();

    public Property() {
    }

    // ===== Calculated from the units =====

    public boolean isBuilding() {
        return BUILDING.equals(type);
    }

    public int getUnitCount() {
        return units.size();
    }

    public int getOccupiedCount() {
        int count = 0;
        for (Unit unit : units) {
            if (unit.isOccupied()) count++;
        }
        return count;
    }

    /** True when every unit is rented. */
    public boolean isOccupied() {
        return !units.isEmpty() && getOccupiedCount() == units.size();
    }

    /** Total rent of all units per month. */
    public BigDecimal getMonthlyRent() {
        BigDecimal total = BigDecimal.ZERO;
        for (Unit unit : units) {
            total = total.add(unit.getMonthlyRent());
        }
        return total;
    }

    /** For a single property: its only unit. */
    public Unit getMainUnit() {
        return units.isEmpty() ? null : units.get(0);
    }

    public void addUnit(Unit unit) {
        unit.setProperty(this);
        units.add(unit);
    }

    public boolean isHasPhoto() {
        return photoFile != null;
    }

    // ===== Getters and setters =====

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Landlord getLandlord() { return landlord; }
    public void setLandlord(Landlord landlord) { this.landlord = landlord; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPhotoFile() { return photoFile; }
    public void setPhotoFile(String photoFile) { this.photoFile = photoFile; }

    public List<Unit> getUnits() { return units; }
}
