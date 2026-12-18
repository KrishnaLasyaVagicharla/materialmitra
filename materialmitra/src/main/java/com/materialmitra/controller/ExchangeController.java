package com.materialmitra.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.materialmitra.dto.ExchangeResponse;
import com.materialmitra.dto.HandoverRequestDto;
import com.materialmitra.dto.HandoverResponse;
import com.materialmitra.dto.ScheduleRequestDto;
import com.materialmitra.service.ExchangeService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/exchanges")
public class ExchangeController {

    private final ExchangeService exchangeService;

    public ExchangeController(ExchangeService exchangeService) {
        this.exchangeService = exchangeService;
    }

    @GetMapping("/mine")
    public List<ExchangeResponse> mine(Authentication auth) {
        return exchangeService.mine(auth.getName());
    }

    @PostMapping("/{id}/schedule")
    public ExchangeResponse schedule(@PathVariable Long id,
                                     @Valid @RequestBody ScheduleRequestDto dto,
                                     Authentication auth) {
        return exchangeService.schedule(auth.getName(), id, dto.getPickupSlot());
    }

    @PostMapping("/{id}/handover")
    public ResponseEntity<HandoverResponse> handover(@PathVariable Long id,
                                                     @Valid @RequestBody HandoverRequestDto dto,
                                                     Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(exchangeService.confirmHandover(auth.getName(), id, dto.getQuantity()));
    }
}