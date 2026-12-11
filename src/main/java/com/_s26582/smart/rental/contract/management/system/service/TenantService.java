package com._s26582.smart.rental.contract.management.system.service;

import com._s26582.smart.rental.contract.management.system.config.CurrentUser;
import com._s26582.smart.rental.contract.management.system.model.Tenant;
import com._s26582.smart.rental.contract.management.system.repository.LandlordRepository;
import com._s26582.smart.rental.contract.management.system.repository.TenantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Tenant business logic. Each landlord has their own tenants.
 */
@Service
@Transactional
public class TenantService {

    private final TenantRepository tenantRepository;
    private final LandlordRepository landlordRepository;

    public TenantService(TenantRepository tenantRepository, LandlordRepository landlordRepository) {
        this.tenantRepository = tenantRepository;
        this.landlordRepository = landlordRepository;
    }

    @Transactional(readOnly = true)
    public List<Tenant> findAll() {
        return tenantRepository.findByLandlordUsernameOrderByFullNameAsc(CurrentUser.username());
    }

    /** One of my tenants. Another landlord's tenant = not found. */
    @Transactional(readOnly = true)
    public Optional<Tenant> findById(Long id) {
        if (id == null) return Optional.empty();
        return tenantRepository.findByIdAndLandlordUsername(id, CurrentUser.username());
    }

    /** Adds a new tenant or updates an existing one. */
    public Tenant save(Tenant form) {
        check(!isBlank(form.getFullName()), "error.tenantName");
        check(!isBlank(form.getPhone()), "error.phone");
        check(isBlank(form.getEmail()) || form.getEmail().contains("@"), "error.email");

        String idNumber = isBlank(form.getIdNumber()) ? null : form.getIdNumber().trim();
        if (idNumber != null) {
            Optional<Tenant> other = tenantRepository.findByLandlordUsernameAndIdNumberIgnoreCase(CurrentUser.username(), idNumber);
            check(!other.isPresent() || other.get().getId().equals(form.getId()), "error.idUsed");
        }

        Tenant tenant;
        if (form.getId() == null) {
            tenant = new Tenant();
            tenant.setLandlord(landlordRepository.findByUsernameIgnoreCase(CurrentUser.username())
                    .orElseThrow(() -> new IllegalArgumentException("error.notFound")));
        } else {
            tenant = findById(form.getId()).orElseThrow(() -> new IllegalArgumentException("error.notFound"));
        }

        tenant.setFullName(form.getFullName().trim());
        tenant.setPhone(form.getPhone().trim());
        tenant.setEmail(isBlank(form.getEmail()) ? null : form.getEmail().trim());
        tenant.setIdNumber(idNumber);
        return tenantRepository.save(tenant);
    }

    private boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    private void check(boolean condition, String message) {
        if (!condition) throw new IllegalArgumentException(message);
    }
}
