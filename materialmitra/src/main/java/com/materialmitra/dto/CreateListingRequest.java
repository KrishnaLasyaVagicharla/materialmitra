package com.materialmitra.dto;

import java.math.BigDecimal;

import com.materialmitra.entity.Category;
import com.materialmitra.entity.ConditionGrade;
import com.materialmitra.entity.Unit;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateListingRequest {

    @NotNull(message = "Category is required")
    private Category category;

    @NotBlank(message = "Title is required")
    @Size(max = 150, message = "Title must be at most 150 characters")
    private String title;

    @Size(max = 1000, message = "Description must be at most 1000 characters")
    private String description;

    @Size(max = 255, message = "Composition must be at most 255 characters")
    private String composition;

    @Size(max = 100, message = "Dimensions must be at most 100 characters")
    private String dimensions;

    @NotNull(message = "Quantity is required")
    @DecimalMin(value = "0.01", message = "Quantity must be greater than zero")
    private BigDecimal quantity;

    @NotNull(message = "Unit is required")
    private Unit unit;

    @NotNull(message = "Condition grade is required")
    private ConditionGrade conditionGrade;

    @NotBlank(message = "Location is required")
    @Size(max = 200, message = "Location must be at most 200 characters")
    private String location;

    @Size(max = 255, message = "Pickup terms must be at most 255 characters")
    private String pickupTerms;
}