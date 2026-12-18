package com.materialmitra.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResolveDisputeDto {

    @NotNull(message = "Final quantity is required")
    @DecimalMin(value = "0.01", message = "Final quantity must be greater than zero")
    private BigDecimal finalQuantity;

    @NotBlank(message = "A note explaining the decision is required")
    @Size(max = 255, message = "Note must be at most 255 characters")
    private String note;
}