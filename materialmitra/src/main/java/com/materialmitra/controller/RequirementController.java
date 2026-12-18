package com.materialmitra.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.materialmitra.dto.CreateRequirementDto;
import com.materialmitra.dto.RequirementResponse;
import com.materialmitra.dto.SupplierOption;
import com.materialmitra.service.RequirementService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/requirements")
public class RequirementController {

    private final RequirementService requirementService;

    public RequirementController(RequirementService requirementService) {
        this.requirementService = requirementService;
    }

    @PostMapping
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<RequirementResponse> create(@Valid @RequestBody CreateRequirementDto dto,
                                                      Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(requirementService.create(auth.getName(), dto));
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('BUYER')")
    public List<RequirementResponse> mine(Authentication auth) {
        return requirementService.mine(auth.getName());
    }

    @GetMapping("/for-me")
    @PreAuthorize("hasRole('SUPPLIER')")
    public List<RequirementResponse> forMe(Authentication auth) {
        return requirementService.forSupplier(auth.getName());
    }

    @GetMapping("/suppliers")
    @PreAuthorize("hasRole('BUYER')")
    public List<SupplierOption> suppliers() {
        return requirementService.suppliers();
    }
}