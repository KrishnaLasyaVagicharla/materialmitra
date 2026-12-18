package com.materialmitra.dto;

import java.math.BigDecimal;

import com.materialmitra.entity.Exchange;
import com.materialmitra.entity.ExchangeStatus;
import com.materialmitra.entity.HandoverProof;
import com.materialmitra.entity.Unit;

import lombok.Getter;

@Getter
public class DisputeResponse {

    private final Long exchangeId;
    private final String listingTitle;
    private final Unit unit;
    private final String supplierName;
    private final String buyerName;
    private final BigDecimal agreedQty;
    private final BigDecimal supplierQty;
    private final BigDecimal buyerQty;
    private final BigDecimal verifiedQty;
    private final String verifierNote;
    private final ExchangeStatus status;

    public DisputeResponse(Exchange e, HandoverProof p) {
        this.exchangeId = e.getId();
        this.listingTitle = e.getRequest().getListing().getTitle();
        this.unit = e.getRequest().getListing().getUnit();
        this.supplierName = e.getRequest().getListing().getSupplier().getName();
        this.buyerName = e.getRequest().getBuyer().getName();
        this.agreedQty = e.getAgreedQty();
        this.supplierQty = p.getSupplierQty();
        this.buyerQty = p.getBuyerQty();
        this.verifiedQty = p.getVerifiedQty();
        this.verifierNote = p.getVerifierNote();
        this.status = e.getStatus();
    }
}