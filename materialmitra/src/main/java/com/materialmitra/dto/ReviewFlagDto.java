package com.materialmitra.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReviewFlagDto {

    @NotNull(message = "Decision is required (UPHELD or DISMISSED)")
    private com.materialmitra.entity.FlagStatus decision;

    @NotBlank(message = "A note explaining the decision is required")
    @Size(max = 255, message = "Note must be at most 255 characters")
    private String note;
}