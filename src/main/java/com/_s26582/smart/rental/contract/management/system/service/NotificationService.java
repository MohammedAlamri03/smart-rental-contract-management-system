package com._s26582.smart.rental.contract.management.system.service;

import com._s26582.smart.rental.contract.management.system.model.Contract;
import com._s26582.smart.rental.contract.management.system.model.Landlord;
import com._s26582.smart.rental.contract.management.system.model.Notification;
import com._s26582.smart.rental.contract.management.system.model.Payment;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Automatic reminders, shown on the home page under "Needs attention"
 * (their number is shown on the bell in the top bar).
 *
 * Created from the data each time. The number of days comes from Settings:
 *   1. Late payments          (late for at least "overdueAfterDays" days)
 *   2. Payments due soon      (due in the next "dueSoonDays" days)
 *   3. Contracts ending soon  (ending in the next "contractEndDays" days)
 */
@Service
public class NotificationService {

    private final PaymentService paymentService;
    private final ContractService contractService;

    private final SettingsService settingsService;

    public NotificationService(PaymentService paymentService, ContractService contractService, SettingsService settingsService) {
        this.paymentService = paymentService;
        this.contractService = contractService;
        this.settingsService = settingsService;
    }

    public List<Notification> findAll() {
        List<Notification> list = new ArrayList<>();
        LocalDate today = LocalDate.now();
        Landlord settings = settingsService.getLandlord();
        if (settings == null) return list;          // a visitor (not logged in) has no reminders

        // 1. and 2. Payments that are late or due soon
        for (Payment p : paymentService.findAll()) {
            if (p.isPaid()) continue;
            Contract c = p.getContract();
            if (p.isOverdue()) {
                if (p.getDaysLate() < settings.getOverdueAfterDays()) continue;    // still inside the grace period
                list.add(new Notification("overdue", c.getTenant().getFullName(), c.getUnitLabel(),
                        p.getAmountDue(), p.getDueDate(), p.getDaysLate(), c.getId()));
            } else if (!p.getDueDate().isAfter(today.plusDays(settings.getDueSoonDays()))) {
                list.add(new Notification("dueSoon", c.getTenant().getFullName(), c.getUnitLabel(),
                        p.getAmountDue(), p.getDueDate(), -p.getDaysLate(), c.getId()));
            }
        }

        // 3. Contracts that end soon (and were not renewed yet)
        for (Contract c : contractService.findAll()) {
            long daysLeft = c.getDaysLeft();
            if (c.isOpen() && c.isCurrent() && daysLeft <= settings.getContractEndDays()) {
                list.add(new Notification("ending", c.getTenant().getFullName(), c.getUnitLabel(),
                        null, c.getEndDate(), daysLeft, c.getId()));
            }
        }
        return list;
    }

    /** How many contracts end soon (for the number on the home page). */
    public int count() {
        return findAll().size();
    }

    public int countEnding() {
        int count = 0;
        for (Notification n : findAll()) if (n.getType().equals("ending")) count++;
        return count;
    }
}
