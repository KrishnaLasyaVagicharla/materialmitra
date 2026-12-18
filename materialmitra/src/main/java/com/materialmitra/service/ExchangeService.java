package com.materialmitra.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.materialmitra.dto.ExchangeResponse;
import com.materialmitra.dto.HandoverResponse;
import com.materialmitra.entity.Exchange;
import com.materialmitra.entity.ExchangeStatus;
import com.materialmitra.entity.HandoverProof;
import com.materialmitra.entity.Role;
import com.materialmitra.entity.User;
import com.materialmitra.exception.BusinessException;
import com.materialmitra.repository.ExchangeRepository;
import com.materialmitra.repository.HandoverProofRepository;
import com.materialmitra.repository.UserRepository;

@Service
public class ExchangeService {

    private final ExchangeRepository exchangeRepository;
    private final UserRepository userRepository;
    private final HandoverProofRepository handoverRepository;
    private final NotificationService notificationService;

    public ExchangeService(ExchangeRepository exchangeRepository,
                           UserRepository userRepository,
                           HandoverProofRepository handoverRepository,
                           NotificationService notificationService) {
        this.exchangeRepository = exchangeRepository;
        this.userRepository = userRepository;
        this.handoverRepository = handoverRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<ExchangeResponse> mine(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("User not found"));
        List<Exchange> list;
        if (user.getRole() == Role.BUYER) {
            list = exchangeRepository.findByRequestBuyerIdOrderByCreatedAtDesc(user.getId());
        } else if (user.getRole() == Role.SUPPLIER) {
            list = exchangeRepository.findByRequestListingSupplierIdOrderByCreatedAtDesc(user.getId());
        } else {
            list = exchangeRepository.findAll();
        }
        return list.stream().map(ExchangeResponse::new).toList();
    }

    @Transactional
    public ExchangeResponse schedule(String email, Long exchangeId, LocalDateTime slot) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("User not found"));
        Exchange exchange = exchangeRepository.findById(exchangeId)
                .orElseThrow(() -> new BusinessException("Exchange not found"));

        boolean isBuyer = exchange.getRequest().getBuyer().getId().equals(user.getId());
        boolean isSupplier = exchange.getRequest().getListing().getSupplier().getId().equals(user.getId());
        if (!isBuyer && !isSupplier) {
            throw new AccessDeniedException("Not your exchange");
        }
        if (exchange.getStatus() != ExchangeStatus.PENDING_SCHEDULE
                && exchange.getStatus() != ExchangeStatus.SCHEDULED) {
            throw new BusinessException("This exchange can no longer be scheduled");
        }

        exchange.setPickupSlot(slot);
        exchange.setStatus(ExchangeStatus.SCHEDULED);
        exchangeRepository.save(exchange);

        User other = isBuyer ? exchange.getRequest().getListing().getSupplier()
                             : exchange.getRequest().getBuyer();
        notificationService.notify(other,
                user.getName() + " scheduled the pickup of "
                        + exchange.getRequest().getListing().getTitle()
                        + " for " + slot.toString().replace('T', ' '));

        return new ExchangeResponse(exchange);
    }

    @Transactional
    public HandoverResponse confirmHandover(String email, Long exchangeId, BigDecimal quantity) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("User not found"));
        Exchange exchange = exchangeRepository.findByIdForUpdate(exchangeId)
                .orElseThrow(() -> new BusinessException("Exchange not found"));

        boolean isBuyer = exchange.getRequest().getBuyer().getId().equals(user.getId());
        boolean isSupplier = exchange.getRequest().getListing().getSupplier().getId().equals(user.getId());
        if (!isBuyer && !isSupplier) {
            throw new AccessDeniedException("Not your exchange");
        }
        if (exchange.getStatus() != ExchangeStatus.SCHEDULED) {
            throw new BusinessException("Handover can only be confirmed for a scheduled exchange");
        }
        if (quantity.compareTo(exchange.getAgreedQty()) > 0) {
            throw new BusinessException("Handed-over quantity cannot be more than the agreed quantity");
        }

        HandoverProof proof = handoverRepository.findByExchangeId(exchangeId).orElseGet(() -> {
            HandoverProof p = new HandoverProof();
            p.setExchange(exchange);
            return p;
        });

        LocalDateTime now = LocalDateTime.now();
        if (isSupplier) {
            if (proof.getSupplierQty() != null) {
                throw new BusinessException("The supplier has already confirmed this handover");
            }
            proof.setSupplierQty(quantity);
            proof.setSupplierConfirmedAt(now);
        } else {
            if (proof.getBuyerQty() != null) {
                throw new BusinessException("The buyer has already confirmed this handover");
            }
            proof.setBuyerQty(quantity);
            proof.setBuyerConfirmedAt(now);
        }

        String title = exchange.getRequest().getListing().getTitle();
        User other = isBuyer ? exchange.getRequest().getListing().getSupplier()
                             : exchange.getRequest().getBuyer();

        String message;
        if (proof.getSupplierQty() != null && proof.getBuyerQty() != null) {
            proof.setConfirmedAt(now);
            if (proof.getSupplierQty().compareTo(proof.getBuyerQty()) == 0) {
                proof.setVerifiedQty(proof.getSupplierQty());
                exchange.setStatus(ExchangeStatus.VERIFIED);
                message = "Both parties agree. Exchange verified.";
                notificationService.notify(other,
                        "Handover of " + title + " is verified (" + proof.getVerifiedQty() + ")");
            } else {
                exchange.setStatus(ExchangeStatus.DISPUTED);
                message = "Quantities do not match. Sent to the verifier for review.";
                notificationService.notify(other,
                        "Quantities for " + title + " do not match. The verifier will review it.");
                userRepository.findAll().stream()
                        .filter(u -> u.getRole() == Role.VERIFIER)
                        .forEach(v -> notificationService.notify(v,
                                "Disputed handover for " + title + " needs your review"));
            }
        } else {
            message = "Your confirmation is saved. Waiting for the other party.";
            notificationService.notify(other,
                    user.getName() + " confirmed the handover of " + title
                            + ". Please confirm your side.");
        }

        handoverRepository.save(proof);
        exchangeRepository.save(exchange);
        return new HandoverResponse(proof, exchange.getStatus(), message);
    }
}