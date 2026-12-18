package com.materialmitra.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.materialmitra.entity.BuyerRequirement;
import com.materialmitra.entity.Category;
import com.materialmitra.entity.RequirementStatus;
import com.materialmitra.entity.Unit;

import lombok.Getter;

@Getter
public class RequirementResponse {

    private final Long id;
    private final String buyerName;
    private final Category category;
    private final String title;
    private final BigDecimal quantity;
    private final Unit unit;
    private final String location;
    private final BigDecimal maxBudget;
    private final String notes;
    private final boolean sendToAll;
    private final RequirementStatus status;
    private final LocalDateTime createdAt;

    public RequirementResponse(BuyerRequirement r) {
        this.id = r.getId();
        this.buyerName = r.getBuyer().getName();
        this.category = r.getCategory();
        this.title = r.getTitle();
        this.quantity = r.getQuantity();
        this.unit = r.getUnit();
        this.location = r.getLocation();
        this.maxBudget = r.getMaxBudget();
        this.notes = r.getNotes();
        this.sendToAll = r.isSendToAll();
        this.status = r.getStatus();
        this.createdAt = r.getCreatedAt();
    }
}