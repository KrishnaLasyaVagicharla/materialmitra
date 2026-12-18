package com.materialmitra.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.materialmitra.dto.CreateRequirementDto;
import com.materialmitra.dto.RequirementResponse;
import com.materialmitra.dto.SupplierOption;
import com.materialmitra.entity.BuyerRequirement;
import com.materialmitra.entity.RequirementStatus;
import com.materialmitra.entity.Role;
import com.materialmitra.entity.User;
import com.materialmitra.exception.BusinessException;
import com.materialmitra.repository.BuyerRequirementRepository;
import com.materialmitra.repository.UserRepository;

@Service
public class RequirementService {

    private final BuyerRequirementRepository requirementRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public RequirementService(BuyerRequirementRepository requirementRepository,
                              UserRepository userRepository,
                              NotificationService notificationService) {
        this.requirementRepository = requirementRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public RequirementResponse create(String buyerEmail, CreateRequirementDto dto) {
        User buyer = userRepository.findByEmail(buyerEmail)
                .orElseThrow(() -> new BusinessException("Buyer not found"));

        List<User> targets;
        if (dto.isSendToAll()) {
            targets = userRepository.findByRole(Role.SUPPLIER);
        } else {
            if (dto.getSupplierIds() == null || dto.getSupplierIds().isEmpty()) {
                throw new BusinessException("Choose at least one supplier, or send to all");
            }
            targets = userRepository.findAllById(dto.getSupplierIds()).stream()
                    .filter(u -> u.getRole() == Role.SUPPLIER).toList();
            if (targets.isEmpty()) {
                throw new BusinessException("No valid suppliers selected");
            }
        }

        BuyerRequirement r = new BuyerRequirement();
        r.setBuyer(buyer);
        r.setCategory(dto.getCategory());
        r.setTitle(dto.getTitle().trim());
        r.setQuantity(dto.getQuantity());
        r.setUnit(dto.getUnit());
        r.setLocation(dto.getLocation().trim());
        r.setMaxBudget(dto.getMaxBudget());
        r.setNotes(dto.getNotes());
        r.setSendToAll(dto.isSendToAll());
        r.setTargetSupplierIds(dto.isSendToAll() ? null
                : targets.stream().map(u -> String.valueOf(u.getId())).collect(Collectors.joining(",")));
        r.setStatus(RequirementStatus.OPEN);
        requirementRepository.save(r);

        for (User s : targets) {
            notificationService.notify(s, buyer.getName() + " needs " + dto.getQuantity() + " "
                    + dto.getUnit() + " of " + dto.getTitle() + " near " + dto.getLocation()
                    + ". See Buyer needs.");
        }
        return new RequirementResponse(r);
    }

    @Transactional(readOnly = true)
    public List<RequirementResponse> mine(String buyerEmail) {
        User buyer = userRepository.findByEmail(buyerEmail)
                .orElseThrow(() -> new BusinessException("Buyer not found"));
        return requirementRepository.findByBuyerIdOrderByCreatedAtDesc(buyer.getId())
                .stream().map(RequirementResponse::new).toList();
    }

    // Open requirements addressed to this supplier (sent to all, or listing them)
    @Transactional(readOnly = true)
    public List<RequirementResponse> forSupplier(String supplierEmail) {
        User supplier = userRepository.findByEmail(supplierEmail)
                .orElseThrow(() -> new BusinessException("Supplier not found"));
        String id = String.valueOf(supplier.getId());
        return requirementRepository.findByStatusOrderByCreatedAtDesc(RequirementStatus.OPEN)
                .stream()
                .filter(r -> r.isSendToAll()
                        || (r.getTargetSupplierIds() != null
                            && List.of(r.getTargetSupplierIds().split(",")).contains(id)))
                .map(RequirementResponse::new).toList();
    }

    @Transactional(readOnly = true)
    public List<SupplierOption> suppliers() {
        return userRepository.findByRole(Role.SUPPLIER).stream().map(SupplierOption::new).toList();
    }
}