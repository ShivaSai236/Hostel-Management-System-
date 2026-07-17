package com.hostel.smarthostel.dto;

import com.hostel.smarthostel.entity.OutingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OutingResponse {
    private Long id;
    private String studentName;
    private String rollNo;
    private String reason;
    private LocalDateTime outTime;
    private LocalDateTime expectedReturnTime;
    private LocalDateTime actualReturnTime;
    private OutingStatus status;
    private String qrCodeValue; // populated only once fully approved
}
