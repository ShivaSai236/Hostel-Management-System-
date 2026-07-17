package com.hostel.smarthostel.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApprovalDecisionRequest {

    @NotNull(message = "Decision (approved: true/false) is required")
    private Boolean approved;

    private String remarks;
}
