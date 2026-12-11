package com._s26582.smart.rental.contract.management.system.service;

import com._s26582.smart.rental.contract.management.system.config.CurrentUser;
import com._s26582.smart.rental.contract.management.system.model.Contract;
import com._s26582.smart.rental.contract.management.system.model.ContractForm;
import com._s26582.smart.rental.contract.management.system.model.Property;
import com._s26582.smart.rental.contract.management.system.model.Tenant;
import com._s26582.smart.rental.contract.management.system.model.Unit;
import com._s26582.smart.rental.contract.management.system.repository.ContractRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * Rental contracts.
 *
 * Important rules:
 *  - A contract links one tenant to one unit for a period of time.
 *  - The same unit cannot have two contracts at the same time.
 *  - Saving a contract creates its payment schedule (PaymentService).
 *  - Renewing makes a NEW contract; the old one stays in the history as "Renewed".
 *
 * Uploaded documents are saved in the folder "uploads/contracts".
 */
@Service
@Transactional
public class ContractService {

    /** Uploaded contract documents are saved in this folder (inside the project folder). */
    public static final Path UPLOAD_FOLDER = Paths.get("uploads", "contracts");
    private static final List<String> ALLOWED_FILES = Arrays.asList("pdf", "jpg", "jpeg", "png");

    private final ContractRepository contractRepository;
    private final PropertyService propertyService;
    private final TenantService tenantService;
    private final PaymentService paymentService;

    public ContractService(ContractRepository contractRepository, PropertyService propertyService,
                           TenantService tenantService, PaymentService paymentService) {
        this.contractRepository = contractRepository;
        this.propertyService = propertyService;
        this.tenantService = tenantService;
        this.paymentService = paymentService;
    }

    // ===================== READ =====================

    /** The contracts of the logged-in landlord, newest start date first. */
    @Transactional(readOnly = true)
    public List<Contract> findAll() {
        return contractRepository.findByUnitPropertyLandlordUsernameOrderByStartDateDesc(CurrentUser.username());
    }

    /** One of my contracts, or null. */
    @Transactional(readOnly = true)
    public Contract findById(Long id) {
        if (id == null) return null;
        return contractRepository.findByIdAndUnitPropertyLandlordUsername(id, CurrentUser.username()).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Contract> findByTenant(Tenant tenant) {
        return contractRepository.findByTenantOrderByStartDateDesc(tenant);
    }

    @Transactional(readOnly = true)
    public boolean hasContracts(Property property) {
        return contractRepository.existsByUnitProperty(property);
    }

    @Transactional(readOnly = true)
    public boolean hasContracts(Unit unit) {
        return contractRepository.existsByUnit(unit);
    }

    /** The contract running today for this unit, or null. */
    public Contract findCurrentContract(Unit unit) {
        return unit.getCurrentContract();
    }

    // ===================== SAVE (add / edit / renew) =====================

    /**
     * Checks the unit, dates and rent (everything except the tenant).
     * The "Rent out" page calls this BEFORE creating a new tenant,
     * so a tenant is never created when the contract is not valid.
     */
    @Transactional(readOnly = true)
    public void checkContractDetails(ContractForm form) {
        Unit unit = propertyService.findUnit(form.getUnitId());
        check(unit != null, "error.unit");
        check(form.getStartDate() != null && form.getEndDate() != null, "error.dates");
        check(form.getEndDate().isAfter(form.getStartDate()), "error.endAfterStart");
        check(form.getMonthlyRent() != null && form.getMonthlyRent().signum() > 0, "error.rent");
        check(Contract.FREQUENCIES.contains(form.getPaymentFrequency()), "error.frequency");
        check(form.getSecurityDeposit() == null || form.getSecurityDeposit().signum() >= 0, "error.amount");
        check(!overlapsAnotherContract(unit, form), "error.overlap");
    }

    public Contract save(ContractForm form) {
        Tenant tenant = tenantService.findById(form.getTenantId()).orElse(null);
        check(tenant != null, "error.tenant");
        checkContractDetails(form);
        Unit unit = propertyService.findUnit(form.getUnitId());

        Contract contract;
        if (form.getId() == null) {
            contract = new Contract();
        } else {
            contract = findById(form.getId());
            check(contract != null, "error.notFound");
            contract.getUnit().getContracts().remove(contract);
            contract.getTenant().getContracts().remove(contract);
        }

        String number = form.getContractNumber() == null ? "" : form.getContractNumber().trim();
        contract.setContractNumber(number.isEmpty() ? "RC-" + LocalDate.now().getYear() : number);
        contract.setTenant(tenant);
        contract.setUnit(unit);
        contract.setStartDate(form.getStartDate());
        contract.setEndDate(form.getEndDate());
        contract.setMonthlyRent(form.getMonthlyRent());
        contract.setPaymentFrequency(form.getPaymentFrequency());
        contract.setSecurityDeposit(form.getSecurityDeposit());
        contract.setNotes(form.getNotes() == null || form.getNotes().trim().isEmpty() ? null : form.getNotes().trim());
        unit.getContracts().add(contract);
        tenant.getContracts().add(contract);

        contract = contractRepository.save(contract);
        if (number.isEmpty()) {
            contract.setContractNumber(String.format("RC-%d-%04d", LocalDate.now().getYear(), contract.getId()));
        }

        // Renewal: the old contract is kept, but marked as "Renewed"
        if (form.getRenewFromId() != null && form.getId() == null) {
            Contract old = findById(form.getRenewFromId());
            if (old != null) old.setRenewed(true);
        }

        paymentService.rebuildSchedule(contract);
        return contract;
    }

    // ===================== TERMINATE / DELETE =====================

    /** Ends the contract today. Future unpaid payments are removed. */
    public void terminate(Long id) {
        Contract contract = findById(id);
        check(contract != null, "error.notFound");
        check(contract.isOpen(), "error.closed");
        contract.setTerminated(true);
        contract.setTerminationDate(LocalDate.now());
        paymentService.removeUnpaidAfter(contract, LocalDate.now());
    }

    /** Cancels the "end contract": the contract runs again and its payments come back. */
    public void reopen(Long id) {
        Contract contract = findById(id);
        check(contract != null, "error.notFound");
        check(contract.isTerminated(), "error.notEnded");
        for (Contract other : contract.getUnit().getContracts()) {
            if (other == contract || other.isTerminated()) continue;
            boolean overlap = !contract.getStartDate().isAfter(other.getEndDate()) && !contract.getEndDate().isBefore(other.getStartDate());
            check(!overlap, "error.overlap");
        }
        contract.setTerminated(false);
        contract.setTerminationDate(null);
        paymentService.rebuildSchedule(contract);
    }

    /** A contract with paid payments cannot be deleted (terminate it instead). */
    public void delete(Long id) {
        Contract contract = findById(id);
        check(contract != null, "error.notFound");
        check(!paymentService.hasPaidPayments(contract), "error.hasPayments");
        contract.getUnit().getContracts().remove(contract);
        contract.getTenant().getContracts().remove(contract);
        contractRepository.delete(contract);
    }

    // ===================== DOCUMENT UPLOAD =====================

    /** Checks the file type BEFORE anything is saved (call this first). */
    public void checkDocument(MultipartFile file) {
        if (file == null || file.isEmpty()) return;    // no file is fine (it is optional)
        check(ALLOWED_FILES.contains(extensionOf(file)), "error.fileType");
    }

    /** Saves the uploaded PDF / image in the uploads folder and links it to the contract. */
    public void saveDocument(Contract contract, MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) return;    // no file chosen: keep the old one
        checkDocument(file);

        String originalName = file.getOriginalFilename() == null ? "document" : file.getOriginalFilename();
        String extension = extensionOf(file);

        Files.createDirectories(UPLOAD_FOLDER);
        String savedName = "contract-" + contract.getId() + "." + extension;
        Files.copy(file.getInputStream(), UPLOAD_FOLDER.resolve(savedName), StandardCopyOption.REPLACE_EXISTING);

        contract.setDocumentName(originalName);
        contract.setDocumentFile(savedName);
        contractRepository.save(contract);
    }

    public Path getDocumentPath(Contract contract) {
        return UPLOAD_FOLDER.resolve(contract.getDocumentFile());
    }

    // ===================== HELPERS =====================

    /** "My Contract.PDF" -> "pdf" */
    private String extensionOf(MultipartFile file) {
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        return name.contains(".") ? name.substring(name.lastIndexOf('.') + 1).toLowerCase() : "";
    }

    private boolean overlapsAnotherContract(Unit unit, ContractForm form) {
        for (Contract other : unit.getContracts()) {
            if (other.getId().equals(form.getId()) || other.isTerminated()) continue;
            boolean overlap = !form.getStartDate().isAfter(other.getEndDate()) && !form.getEndDate().isBefore(other.getStartDate());
            if (overlap) return true;
        }
        return false;
    }

    private void check(boolean condition, String message) {
        if (!condition) throw new IllegalArgumentException(message);
    }
}
