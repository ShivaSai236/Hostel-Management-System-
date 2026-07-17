package com.hostel.smarthostel.service;

import com.hostel.smarthostel.dto.ComplaintCreateRequest;
import com.hostel.smarthostel.entity.Complaint;
import com.hostel.smarthostel.entity.Student;
import com.hostel.smarthostel.repository.ComplaintRepository;
import com.hostel.smarthostel.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final StudentRepository studentRepository;
    private final AuditLogService auditLogService;

    public Complaint fileComplaint(String studentEmail, ComplaintCreateRequest request) {
        Student student = studentRepository.findByUser_Email(studentEmail)
                .orElseThrow(() -> new IllegalStateException("Student profile not found"));

        Complaint complaint = Complaint.builder()
                .student(student)
                .subject(request.getSubject())
                .description(request.getDescription())
                .status(Complaint.ComplaintStatus.OPEN)
                .build();

        complaint = complaintRepository.save(complaint);
        auditLogService.log("Complaint", complaint.getId(), "FILED", studentEmail);
        return complaint;
    }

    public List<Complaint> getForStudent(String studentEmail) {
        Student student = studentRepository.findByUser_Email(studentEmail)
                .orElseThrow(() -> new IllegalStateException("Student profile not found"));
        return complaintRepository.findByStudent_Id(student.getId());
    }

    public List<Complaint> getAll() {
        return complaintRepository.findAll();
    }

    public Complaint updateStatus(Long complaintId, Complaint.ComplaintStatus status, String resolutionNotes, String adminEmail) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new IllegalStateException("Complaint not found"));

        complaint.setStatus(status);
        complaint.setResolutionNotes(resolutionNotes);
        if (status == Complaint.ComplaintStatus.RESOLVED) {
            complaint.setResolvedAt(LocalDateTime.now());
        }

        complaint = complaintRepository.save(complaint);
        auditLogService.log("Complaint", complaint.getId(), "STATUS_UPDATED_" + status, adminEmail);
        return complaint;
    }
}
