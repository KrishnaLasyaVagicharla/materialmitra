package com.materialmitra.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.materialmitra.entity.ExchangeRequest;
import com.materialmitra.entity.RequestStatus;
import com.materialmitra.entity.Unit;

import lombok.Getter;

@Getter
public class RequestResponse {

    private final Long id;
    private final Long listingId;
    private final String listingTitle;
    private final Unit unit;
    private final Long buyerId;
    private final String buyerName;
    private final Long supplierId;
    private final BigDecimal requestedQty;
    private final BigDecimal currentQty;
    private final String proposedTerms;
    private final RequestStatus status;
    private final LocalDateTime createdAt;

    public RequestResponse(ExchangeRequest r) {
        this.id = r.getId();
        this.listingId = r.getListing().getId();
        this.listingTitle = r.getListing().getTitle();
        this.unit = r.getListing().getUnit();
        this.buyerId = r.getBuyer().getId();
        this.buyerName = r.getBuyer().getName();
        this.supplierId = r.getListing().getSupplier().getId();
        this.requestedQty = r.getRequestedQty();
        this.currentQty = r.getCurrentQty();
        this.proposedTerms = r.getProposedTerms();
        this.status = r.getStatus();
        this.createdAt = r.getCreatedAt();
    }
}