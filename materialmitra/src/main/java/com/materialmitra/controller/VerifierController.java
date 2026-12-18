package com.materialmitra.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.materialmitra.dto.DisputeResponse;
import com.materialmitra.dto.FlagResponse;
import com.materialmitra.dto.ResolveDisputeDto;
import com.materialmitra.dto.ReviewFlagDto;
import com.materialmitra.service.FlagService;
import com.materialmitra.service.VerifierService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/verifier")
@PreAuthorize("hasRole('VERIFIER')")
public class VerifierController {

    private final VerifierService verifierService;
    private final FlagService flagService;

    public VerifierController(VerifierService verifierService, FlagService flagService) {
        this.verifierService = verifierService;
        this.flagService = flagService;
    }

    @GetMapping("/disputes")
    public List<DisputeResponse> disputes() {
        return verifierService.disputes();
    }

    @PostMapping("/disputes/{exchangeId}/resolve")
    public DisputeResponse resolve(@PathVariable Long exchangeId,
                                   @Valid @RequestBody ResolveDisputeDto dto) {
        return verifierService.resolve(exchangeId, dto.getFinalQuantity(), dto.getNote());
    }

    @GetMapping("/flags")
    public List<FlagResponse> flags() {
        return flagService.openFlags();
    }

    @PostMapping("/flags/{flagId}/review")
    public FlagResponse review(@PathVariable Long flagId,
                               @Valid @RequestBody ReviewFlagDto dto) {
        return flagService.review(flagId, dto.getDecision(), dto.getNote());
    }
}