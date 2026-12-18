package com.materialmitra.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ScheduleRequestDto {

    @NotNull(message = "Pickup slot is required")
    @Future(message = "Pickup slot must be in the future")
    private LocalDateTime pickupSlot;
}