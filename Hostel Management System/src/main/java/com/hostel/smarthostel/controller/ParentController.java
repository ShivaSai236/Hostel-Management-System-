package com.hostel.smarthostel.controller;

import com.hostel.smarthostel.dto.ApprovalDecisionRequest;
import com.hostel.smarthostel.dto.OutingResponse;
import com.hostel.smarthostel.service.NotificationService;
import com.hostel.smarthostel.service.OutingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parent")
@RequiredArgsConstructor
public class ParentController {

    private final OutingService outingService;
    private final NotificationService notificationService;

    @GetMapping("/outings")
    public ResponseEntity<List<OutingResponse>> childOutings(Authentication auth) {
        return ResponseEntity.ok(outingService.getForParent(auth.getName()));
    }

    @PostMapping("/outings/{id}/decision")
    public ResponseEntity<OutingResponse> decide(Authentication auth,
                                                   @PathVariable Long id,
                                                   @Valid @RequestBody ApprovalDecisionRequest request) {
        OutingResponse response = outingService.parentDecision(
                auth.getName(), id, request.getApproved(), request.getRemarks());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/notifications")
    public ResponseEntity<?> myNotifications(Authentication auth) {
        return ResponseEntity.ok(notificationService.getForUser(auth.getName()));
    }
}
