package com.materialmitra.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.materialmitra.dto.CounterRequestDto;
import com.materialmitra.dto.CreateRequestDto;
import com.materialmitra.dto.RequestResponse;
import com.materialmitra.service.RequestService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/requests")
public class RequestController {

    private final RequestService requestService;

    public RequestController(RequestService requestService) {
        this.requestService = requestService;
    }

    @PostMapping
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<RequestResponse> create(@Valid @RequestBody CreateRequestDto dto,
                                                  Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(requestService.create(auth.getName(), dto));
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('BUYER')")
    public List<RequestResponse> mine(Authentication auth) {
        return requestService.myRequests(auth.getName());
    }

    @GetMapping("/incoming")
    @PreAuthorize("hasRole('SUPPLIER')")
    public List<RequestResponse> incoming(Authentication auth) {
        return requestService.incoming(auth.getName());
    }

    @PostMapping("/{id}/accept")
    @PreAuthorize("hasRole('SUPPLIER')")
    public RequestResponse accept(@PathVariable Long id, Authentication auth) {
        return requestService.accept(auth.getName(), id);
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('SUPPLIER')")
    public RequestResponse reject(@PathVariable Long id, Authentication auth) {
        return requestService.reject(auth.getName(), id);
    }

    @PostMapping("/{id}/counter")
    @PreAuthorize("hasRole('SUPPLIER')")
    public RequestResponse counter(@PathVariable Long id,
                                   @Valid @RequestBody CounterRequestDto dto,
                                   Authentication auth) {
        return requestService.counter(auth.getName(), id, dto);
    }

    @PostMapping("/{id}/accept-counter")
    @PreAuthorize("hasRole('BUYER')")
    public RequestResponse acceptCounter(@PathVariable Long id, Authentication auth) {
        return requestService.acceptCounter(auth.getName(), id);
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('BUYER')")
    public RequestResponse cancel(@PathVariable Long id, Authentication auth) {
        return requestService.cancel(auth.getName(), id);
    }
}