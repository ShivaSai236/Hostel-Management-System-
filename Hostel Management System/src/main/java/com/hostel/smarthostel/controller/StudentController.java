package com.hostel.smarthostel.controller;

import com.hostel.smarthostel.dto.ComplaintCreateRequest;
import com.hostel.smarthostel.dto.OutingCreateRequest;
import com.hostel.smarthostel.dto.OutingResponse;
import com.hostel.smarthostel.entity.Complaint;
import com.hostel.smarthostel.service.ComplaintService;
import com.hostel.smarthostel.service.NotificationService;
import com.hostel.smarthostel.service.OutingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentController {

    private final OutingService outingService;
    private final ComplaintService complaintService;
    private final NotificationService notificationService;

    @PostMapping("/outings")
    public ResponseEntity<OutingResponse> createOuting(Authentication auth,
                                                         @Valid @RequestBody OutingCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(outingService.createOuting(auth.getName(), request));
    }

    @GetMapping("/outings")
    public ResponseEntity<List<OutingResponse>> myOutings(Authentication auth) {
        return ResponseEntity.ok(outingService.getForStudent(auth.getName()));
    }

    @PostMapping("/complaints")
    public ResponseEntity<Complaint> fileComplaint(Authentication auth,
                                                     @Valid @RequestBody ComplaintCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(complaintService.fileComplaint(auth.getName(), request));
    }

    @GetMapping("/complaints")
    public ResponseEntity<List<Complaint>> myComplaints(Authentication auth) {
        return ResponseEntity.ok(complaintService.getForStudent(auth.getName()));
    }

    @GetMapping("/notifications")
    public ResponseEntity<?> myNotifications(Authentication auth) {
        return ResponseEntity.ok(notificationService.getForUser(auth.getName()));
    }
}
