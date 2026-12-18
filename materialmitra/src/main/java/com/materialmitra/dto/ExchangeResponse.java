package com.materialmitra.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.materialmitra.entity.Exchange;
import com.materialmitra.entity.ExchangeStatus;
import com.materialmitra.entity.Unit;

import lombok.Getter;

@Getter
public class ExchangeResponse {

    private final Long id;
    private final Long requestId;
    private final Long listingId;
    private final String listingTitle;
    private final Unit unit;
    private final Long supplierId;
    private final String supplierName;
    private final Long buyerId;
    private final String buyerName;
    private final BigDecimal agreedQty;
    private final LocalDateTime pickupSlot;
    private final ExchangeStatus status;
    private final LocalDateTime createdAt;

    public ExchangeResponse(Exchange e) {
        this.id = e.getId();
        this.requestId = e.getRequest().getId();
        this.listingId = e.getRequest().getListing().getId();
        this.listingTitle = e.getRequest().getListing().getTitle();
        this.unit = e.getRequest().getListing().getUnit();
        this.supplierId = e.getRequest().getListing().getSupplier().getId();
        this.supplierName = e.getRequest().getListing().getSupplier().getName();
        this.buyerId = e.getRequest().getBuyer().getId();
        this.buyerName = e.getRequest().getBuyer().getName();
        this.agreedQty = e.getAgreedQty();
        this.pickupSlot = e.getPickupSlot();
        this.status = e.getStatus();
        this.createdAt = e.getCreatedAt();
    }
}