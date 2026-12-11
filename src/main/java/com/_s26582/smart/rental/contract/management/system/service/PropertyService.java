package com._s26582.smart.rental.contract.management.system.service;

import com._s26582.smart.rental.contract.management.system.config.CurrentUser;
import com._s26582.smart.rental.contract.management.system.model.Landlord;
import com._s26582.smart.rental.contract.management.system.model.Property;
import com._s26582.smart.rental.contract.management.system.model.Unit;
import com._s26582.smart.rental.contract.management.system.repository.LandlordRepository;
import com._s26582.smart.rental.contract.management.system.repository.PropertyRepository;
import com._s26582.smart.rental.contract.management.system.repository.UnitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Property and unit business logic.
 * Every read is filtered by the logged-in landlord, so a landlord never sees another landlord's data.
 *
 * When something is not allowed, methods throw IllegalArgumentException
 * with a message key. The controller shows that message to the user.
 */
@Service
@Transactional
public class PropertyService {

    public static final List<String> TYPES = Arrays.asList("Building", "Apartment", "Villa", "House", "Shop");
    public static final List<String> UNIT_TYPES = Arrays.asList("Apartment", "Shop");

    private final PropertyRepository propertyRepository;
    private final UnitRepository unitRepository;
    private final LandlordRepository landlordRepository;

    public PropertyService(PropertyRepository propertyRepository, UnitRepository unitRepository,
                           LandlordRepository landlordRepository) {
        this.propertyRepository = propertyRepository;
        this.unitRepository = unitRepository;
        this.landlordRepository = landlordRepository;
    }

    // ===================== READ =====================

    /** The properties of the logged-in landlord. */
    @Transactional(readOnly = true)
    public List<Property> findAll() {
        return propertyRepository.findByLandlordUsernameOrderByIdAsc(CurrentUser.username());
    }

    /** One of my properties. Another landlord's property = not found. */
    @Transactional(readOnly = true)
    public Optional<Property> findById(Long id) {
        if (id == null) return Optional.empty();
        return propertyRepository.findByIdAndLandlordUsername(id, CurrentUser.username());
    }

    @Transactional(readOnly = true)
    public int countUnits() {
        int total = 0;
        for (Property property : findAll()) total += property.getUnitCount();
        return total;
    }

    @Transactional(readOnly = true)
    public int countOccupiedUnits() {
        int total = 0;
        for (Property property : findAll()) total += property.getOccupiedCount();
        return total;
    }

    // ===================== PROPERTIES =====================

    /**
     * Adds a new property or updates an existing one.
     * For a single property, "rent" is saved on its one unit.
     */
    public Property saveProperty(Property form, BigDecimal rent) {
        check(!isBlank(form.getName()), "error.name");
        check(TYPES.contains(form.getType()), "error.type");
        check(form.isBuilding() || (rent != null && rent.signum() > 0), "error.rent");

        if (form.getId() == null) {
            Property property = new Property();
            property.setLandlord(currentLandlord());
            copyDetails(form, property);
            if (!property.isBuilding()) {
                property.addUnit(new Unit(property.getName(), property.getType(), null, rent));
            }
            return propertyRepository.save(property);
        }

        Property existing = getProperty(form.getId());
        check(existing.isBuilding() == form.isBuilding(), "error.buildingType");
        copyDetails(form, existing);

        if (!existing.isBuilding()) {
            Unit unit = existing.getMainUnit();
            unit.setUnitNumber(existing.getName());
            unit.setType(existing.getType());
            unit.setMonthlyRent(rent);
        }
        return existing;
    }

    /** A property with rented units or contract history cannot be deleted. */
    public void deleteProperty(Long id) {
        Property property = getProperty(id);
        check(property.getOccupiedCount() == 0, "error.propertyRented");
        propertyRepository.delete(property);
    }

    // ===================== UNITS (buildings only) =====================

    public void saveUnit(Long propertyId, Unit form) {
        Property building = getProperty(propertyId);
        check(building.isBuilding(), "error.notBuilding");
        check(!isBlank(form.getUnitNumber()), "error.unitNumber");
        check(UNIT_TYPES.contains(form.getType()), "error.type");
        check(form.getMonthlyRent() != null && form.getMonthlyRent().signum() > 0, "error.rent");

        String number = form.getUnitNumber().trim();
        boolean taken = form.getId() == null
                ? unitRepository.existsByPropertyIdAndUnitNumberIgnoreCase(building.getId(), number)
                : unitRepository.existsByPropertyIdAndUnitNumberIgnoreCaseAndIdNot(building.getId(), number, form.getId());
        check(!taken, "error.unitUsed");

        Unit unit;
        if (form.getId() == null) {
            unit = new Unit();
            building.addUnit(unit);
        } else {
            unit = getUnit(building, form.getId());
        }
        unit.setUnitNumber(number);
        unit.setType(form.getType());
        unit.setFloor(isBlank(form.getFloor()) ? null : form.getFloor().trim());
        unit.setMonthlyRent(form.getMonthlyRent());
    }

    /** A rented unit, or one with contract history, cannot be deleted. */
    public void deleteUnit(Long propertyId, Long unitId) {
        Property building = getProperty(propertyId);
        Unit unit = getUnit(building, unitId);
        check(!unit.isOccupied(), "error.unitRented");
        building.getUnits().remove(unit);
    }

    /** One of my units, or null. */
    @Transactional(readOnly = true)
    public Unit findUnit(Long unitId) {
        if (unitId == null) return null;
        return unitRepository.findByIdAndPropertyLandlordUsername(unitId, CurrentUser.username()).orElse(null);
    }

    // ===================== HELPERS =====================

    private void copyDetails(Property from, Property to) {
        to.setName(from.getName().trim());
        to.setType(from.getType());
        to.setAddress(clean(from.getAddress()));
        to.setCity(clean(from.getCity()));
        to.setDescription(isBlank(from.getDescription()) ? null : from.getDescription().trim());
    }

    private Landlord currentLandlord() {
        return landlordRepository.findByUsernameIgnoreCase(CurrentUser.username())
                .orElseThrow(() -> new IllegalArgumentException("error.notFound"));
    }

    private Property getProperty(Long id) {
        return findById(id).orElseThrow(() -> new IllegalArgumentException("error.notFound"));
    }

    private Unit getUnit(Property building, Long unitId) {
        for (Unit unit : building.getUnits()) {
            if (unit.getId().equals(unitId)) return unit;
        }
        throw new IllegalArgumentException("error.notFound");
    }

    // ===================== PHOTO =====================

    /** Photos are saved in this folder (inside the project folder). */
    public static final Path PHOTO_FOLDER = Paths.get("uploads", "properties");
    private static final List<String> PHOTO_TYPES = Arrays.asList("jpg", "jpeg", "png", "webp");

    /** Checks the photo type BEFORE saving anything. No photo is fine (it is optional). */
    public void checkPhoto(MultipartFile photo) {
        if (photo == null || photo.isEmpty()) return;
        if (!PHOTO_TYPES.contains(extensionOf(photo))) throw new IllegalArgumentException("error.photoType");
    }

    /**
     * Saves the photo as "property-5-1732870000000.jpg" (a new photo replaces the old one).
     * The time in the name makes every new photo a new link, so the browser does not show the old one.
     */
    public void savePhoto(Property property, MultipartFile photo) throws IOException {
        if (photo == null || photo.isEmpty()) return;          // no new photo: keep the old one
        checkPhoto(photo);
        Files.createDirectories(PHOTO_FOLDER);
        if (property.getPhotoFile() != null) Files.deleteIfExists(PHOTO_FOLDER.resolve(property.getPhotoFile()));

        String fileName = "property-" + property.getId() + "-" + System.currentTimeMillis() + "." + extensionOf(photo);
        Files.copy(photo.getInputStream(), PHOTO_FOLDER.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
        property.setPhotoFile(fileName);
        propertyRepository.save(property);
    }

    /** "My House.JPG" -> "jpg" */
    private String extensionOf(MultipartFile file) {
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        return name.contains(".") ? name.substring(name.lastIndexOf('.') + 1).toLowerCase() : "";
    }

    private boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    private String clean(String text) {
        return text == null ? "" : text.trim();
    }

    private void check(boolean condition, String message) {
        if (!condition) throw new IllegalArgumentException(message);
    }
}
