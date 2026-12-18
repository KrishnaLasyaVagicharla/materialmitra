package com.materialmitra.dto;

import java.math.BigDecimal;
import java.util.List;

import com.materialmitra.entity.Category;
import com.materialmitra.entity.Unit;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateRequirementDto {

    @NotNull(message = "Category is required")
    private Category category;

    @NotBlank(message = "Title is required")
    @Size(max = 150, message = "Title must be at most 150 characters")
    private String title;

    @NotNull(message = "Quantity is required")
    @DecimalMin(value = "0.01", message = "Quantity must be greater than zero")
    private BigDecimal quantity;

    @NotNull(message = "Unit is required")
    private Unit unit;

    @NotBlank(message = "Location is required")
    @Size(max = 200, message = "Location must be at most 200 characters")
    private String location;

    @DecimalMin(value = "0.00", message = "Budget cannot be negative")
    private BigDecimal maxBudget;

    @Size(max = 500, message = "Notes must be at most 500 characters")
    private String notes;

    private boolean sendToAll;

    private List<Long> supplierIds;
}