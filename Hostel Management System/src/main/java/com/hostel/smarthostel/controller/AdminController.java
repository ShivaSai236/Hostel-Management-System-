package com.hostel.smarthostel.controller;

import com.hostel.smarthostel.dto.OutingResponse;
import com.hostel.smarthostel.entity.AuditLog;
import com.hostel.smarthostel.entity.Complaint;
import com.hostel.smarthostel.entity.User;
import com.hostel.smarthostel.repository.AuditLogRepository;
import com.hostel.smarthostel.repository.UserRepository;
import com.hostel.smarthostel.service.ComplaintService;
import com.hostel.smarthostel.service.OutingService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final OutingService outingService;
    private final ComplaintService complaintService;
    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;

    @GetMapping("/outings")
    public List<OutingResponse> allOutings() {
        return outingService.getAll();
    }

    @GetMapping("/complaints")
    public List<Complaint> allComplaints() {
        return complaintService.getAll();
    }

    @PutMapping("/complaints/{id}/status")
    public Complaint updateComplaint(Authentication auth,
                                      @PathVariable Long id,
                                      @RequestBody Map<String, String> body) {
        Complaint.ComplaintStatus status = Complaint.ComplaintStatus.valueOf(body.get("status"));
        String notes = body.get("resolutionNotes");
        return complaintService.updateStatus(id, status, notes, auth.getName());
    }

    @GetMapping("/users")
    public List<User> allUsers() {
        return userRepository.findAll();
    }

    @GetMapping("/audit-logs")
    public List<AuditLog> auditLogs() {
        return auditLogRepository.findAll();
    }
}
