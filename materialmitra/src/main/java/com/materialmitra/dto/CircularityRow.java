package com.materialmitra.dto;

import java.math.BigDecimal;

import com.materialmitra.entity.Category;
import com.materialmitra.entity.Unit;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CircularityRow {

    private final Category category;
    private final Unit unit;
    private BigDecimal listedQty = BigDecimal.ZERO;
    private BigDecimal requestedQty = BigDecimal.ZERO;
    private BigDecimal reservedQty = BigDecimal.ZERO;
    private BigDecimal verifiedQty = BigDecimal.ZERO;

    public CircularityRow(Category category, Unit unit) {
        this.category = category;
        this.unit = unit;
    }
}