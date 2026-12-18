package com.materialmitra.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.materialmitra.dto.ExchangeResponse;
import com.materialmitra.entity.Exchange;
import com.materialmitra.entity.ExchangeStatus;
import com.materialmitra.entity.Role;
import com.materialmitra.entity.User;
import com.materialmitra.exception.BusinessException;
import com.materialmitra.repository.ExchangeRepository;
import com.materialmitra.repository.UserRepository;

@Service
public class ExchangeService {

    private final ExchangeRepository exchangeRepository;
    private final UserRepository userRepository;

    public ExchangeService(ExchangeRepository exchangeRepository, UserRepository userRepository) {
        this.exchangeRepository = exchangeRepository;
        this.userRepository = userRepository;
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
        return new ExchangeResponse(exchange);
    }
}