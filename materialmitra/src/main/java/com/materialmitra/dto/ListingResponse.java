package com.materialmitra.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.materialmitra.entity.Category;
import com.materialmitra.entity.ConditionGrade;
import com.materialmitra.entity.ListingStatus;
import com.materialmitra.entity.MaterialListing;
import com.materialmitra.entity.Unit;

import lombok.Getter;

@Getter
public class ListingResponse {

    private final Long id;
    private final Long supplierId;
    private final String supplierName;
    private final Category category;
    private final String title;
    private final String description;
    private final String composition;
    private final String dimensions;
    private final BigDecimal totalQuantity;
    private final BigDecimal availableQuantity;
    private final Unit unit;
    private final ConditionGrade conditionGrade;
    private final String location;
    private final String pickupTerms;
    private final String imageUrl;
    private final ListingStatus status;
    private final LocalDateTime createdAt;

    public ListingResponse(MaterialListing l) {
        this.id = l.getId();
        this.supplierId = l.getSupplier().getId();
        this.supplierName = l.getSupplier().getName();
        this.category = l.getCategory();
        this.title = l.getTitle();
        this.description = l.getDescription();
        this.composition = l.getComposition();
        this.dimensions = l.getDimensions();
        this.totalQuantity = l.getTotalQuantity();
        this.availableQuantity = l.getAvailableQuantity();
        this.unit = l.getUnit();
        this.conditionGrade = l.getConditionGrade();
        this.location = l.getLocation();
        this.pickupTerms = l.getPickupTerms();
        this.imageUrl = l.getImageUrl();
        this.status = l.getStatus();
        this.createdAt = l.getCreatedAt();
    }
}