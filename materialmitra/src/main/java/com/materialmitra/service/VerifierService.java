package com.materialmitra.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.materialmitra.dto.DisputeResponse;
import com.materialmitra.entity.Exchange;
import com.materialmitra.entity.ExchangeStatus;
import com.materialmitra.entity.HandoverProof;
import com.materialmitra.exception.BusinessException;
import com.materialmitra.repository.ExchangeRepository;
import com.materialmitra.repository.HandoverProofRepository;

@Service
public class VerifierService {

    private final ExchangeRepository exchangeRepository;
    private final HandoverProofRepository handoverRepository;
    private final NotificationService notificationService;

    public VerifierService(ExchangeRepository exchangeRepository,
                           HandoverProofRepository handoverRepository,
                           NotificationService notificationService) {
        this.exchangeRepository = exchangeRepository;
        this.handoverRepository = handoverRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<DisputeResponse> disputes() {
        return exchangeRepository.findByStatusOrderByUpdatedAtAsc(ExchangeStatus.DISPUTED)
                .stream()
                .map(e -> new DisputeResponse(e,
                        handoverRepository.findByExchangeId(e.getId()).orElseThrow()))
                .toList();
    }

    @Transactional
    public DisputeResponse resolve(Long exchangeId, BigDecimal finalQuantity, String note) {
        Exchange exchange = exchangeRepository.findByIdForUpdate(exchangeId)
                .orElseThrow(() -> new BusinessException("Exchange not found"));
        if (exchange.getStatus() != ExchangeStatus.DISPUTED) {
            throw new BusinessException("Only a disputed exchange can be resolved");
        }
        if (finalQuantity.compareTo(exchange.getAgreedQty()) > 0) {
            throw new BusinessException("Final quantity cannot be more than the agreed quantity");
        }

        HandoverProof proof = handoverRepository.findByExchangeId(exchangeId)
                .orElseThrow(() -> new BusinessException("Handover proof not found"));
        proof.setVerifiedQty(finalQuantity);
        proof.setVerifierNote(note.trim());
        proof.setConfirmedAt(LocalDateTime.now());
        handoverRepository.save(proof);

        exchange.setStatus(ExchangeStatus.VERIFIED);
        exchangeRepository.save(exchange);

        String title = exchange.getRequest().getListing().getTitle();
        String text = "The verifier resolved the dispute for " + title
                + ". Final quantity: " + finalQuantity;
        notificationService.notify(exchange.getRequest().getBuyer(), text);
        notificationService.notify(exchange.getRequest().getListing().getSupplier(), text);

        return new DisputeResponse(exchange, proof);
    }
}