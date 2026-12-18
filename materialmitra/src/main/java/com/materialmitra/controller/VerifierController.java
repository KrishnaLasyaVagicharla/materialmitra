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
import com.materialmitra.dto.ResolveDisputeDto;
import com.materialmitra.service.VerifierService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/verifier")
@PreAuthorize("hasRole('VERIFIER')")
public class VerifierController {

    private final VerifierService verifierService;

    public VerifierController(VerifierService verifierService) {
        this.verifierService = verifierService;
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
}