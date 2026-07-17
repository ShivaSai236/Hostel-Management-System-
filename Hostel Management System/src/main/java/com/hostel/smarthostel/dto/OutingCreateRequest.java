package com.hostel.smarthostel.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OutingCreateRequest {

    @NotBlank(message = "Reason is required")
    private String reason;

    @NotNull(message = "Out time is required")
    private LocalDateTime outTime;

    @NotNull(message = "Expected return time is required")
    @Future(message = "Expected return time must be in the future")
    private LocalDateTime expectedReturnTime;
}
