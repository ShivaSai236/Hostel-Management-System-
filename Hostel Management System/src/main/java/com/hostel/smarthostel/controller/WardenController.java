package com.hostel.smarthostel.controller;

import com.hostel.smarthostel.dto.ApprovalDecisionRequest;
import com.hostel.smarthostel.dto.OutingResponse;
import com.hostel.smarthostel.service.NotificationService;
import com.hostel.smarthostel.service.OutingService;
import com.hostel.smarthostel.service.QRCodeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/warden")
@RequiredArgsConstructor
public class WardenController {

    private final OutingService outingService;
    private final QRCodeService qrCodeService;
    private final NotificationService notificationService;

    @GetMapping("/outings/pending")
    public ResponseEntity<List<OutingResponse>> pendingOutings() {
        return ResponseEntity.ok(outingService.getPendingForWarden());
    }

    @GetMapping("/outings")
    public ResponseEntity<List<OutingResponse>> allOutings() {
        return ResponseEntity.ok(outingService.getAll());
    }

    @PostMapping("/outings/{id}/decision")
    public ResponseEntity<OutingResponse> decide(Authentication auth,
                                                   @PathVariable Long id,
                                                   @Valid @RequestBody ApprovalDecisionRequest request) {
        OutingResponse response = outingService.wardenDecision(
                auth.getName(), id, request.getApproved(), request.getRemarks());
        return ResponseEntity.ok(response);
    }

    /** Gate scan: validates the QR token, marks it used, and completes the outing. */
    @PostMapping("/qr/scan/{codeValue}")
    public ResponseEntity<Map<String, Object>> scanQr(@PathVariable String codeValue) {
        boolean accepted = qrCodeService.validateAndConsume(codeValue);
        // Find outing tied to this code and mark completed
        outingService.markCompleted(
                qrCodeService.findOutingIdByCode(codeValue)
        );
        return ResponseEntity.ok(Map.of("accepted", accepted, "message", "Exit confirmed"));
    }

    @GetMapping(value = "/qr/{codeValue}/image", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> qrImage(@PathVariable String codeValue) throws Exception {
        return ResponseEntity.ok(qrCodeService.renderPng(codeValue));
    }

    @GetMapping("/notifications")
    public ResponseEntity<?> myNotifications(Authentication auth) {
        return ResponseEntity.ok(notificationService.getForUser(auth.getName()));
    }
}
