package com.materialmitra.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.materialmitra.dto.CreateListingRequest;
import com.materialmitra.dto.FlagRequestDto;
import com.materialmitra.dto.FlagResponse;
import com.materialmitra.dto.ListingResponse;
import com.materialmitra.entity.Category;
import com.materialmitra.entity.ConditionGrade;
import com.materialmitra.service.FlagService;
import com.materialmitra.service.ListingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/listings")
public class ListingController {

    private final ListingService listingService;
    private final FlagService flagService;

    public ListingController(ListingService listingService, FlagService flagService) {
        this.listingService = listingService;
        this.flagService = flagService;
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPPLIER')")
    public ResponseEntity<ListingResponse> create(@Valid @RequestBody CreateListingRequest request,
                                                  Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(listingService.create(auth.getName(), request));
    }

    @GetMapping
    public Page<ListingResponse> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) ConditionGrade conditionGrade,
            @RequestParam(required = false) String location,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return listingService.search(keyword, category, conditionGrade, location, page, size);
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('SUPPLIER')")
    public List<ListingResponse> mine(Authentication auth) {
        return listingService.mine(auth.getName());
    }

    @PostMapping("/{id}/flags")
    public ResponseEntity<FlagResponse> flag(@PathVariable Long id,
                                             @Valid @RequestBody FlagRequestDto dto,
                                             Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(flagService.flag(auth.getName(), id, dto.getReason()));
    }
    @GetMapping("/{id}")
    public ListingResponse getOne(@PathVariable Long id) {
        return listingService.getOne(id);
    }
}