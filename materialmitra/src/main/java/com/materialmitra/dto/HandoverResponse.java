package com.materialmitra.dto;

import java.math.BigDecimal;

import com.materialmitra.entity.ExchangeStatus;
import com.materialmitra.entity.HandoverProof;

import lombok.Getter;

@Getter
public class HandoverResponse {

    private final Long exchangeId;
    private final ExchangeStatus exchangeStatus;
    private final BigDecimal agreedQty;
    private final BigDecimal supplierQty;
    private final BigDecimal buyerQty;
    private final BigDecimal verifiedQty;
    private final String message;

    public HandoverResponse(HandoverProof p, ExchangeStatus status, String message) {
        this.exchangeId = p.getExchange().getId();
        this.exchangeStatus = status;
        this.agreedQty = p.getExchange().getAgreedQty();
        this.supplierQty = p.getSupplierQty();
        this.buyerQty = p.getBuyerQty();
        this.verifiedQty = p.getVerifiedQty();
        this.message = message;
    }
}