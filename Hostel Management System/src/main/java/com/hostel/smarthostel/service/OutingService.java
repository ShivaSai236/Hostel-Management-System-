package com.hostel.smarthostel.service;

import com.hostel.smarthostel.dto.OutingCreateRequest;
import com.hostel.smarthostel.dto.OutingResponse;
import com.hostel.smarthostel.entity.*;
import com.hostel.smarthostel.repository.ApprovalRepository;
import com.hostel.smarthostel.repository.OutingRequestRepository;
import com.hostel.smarthostel.repository.QRCodeRepository;
import com.hostel.smarthostel.repository.StudentRepository;
import com.hostel.smarthostel.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OutingService {

    private final OutingRequestRepository outingRequestRepository;
    private final StudentRepository studentRepository;
    private final ApprovalRepository approvalRepository;
    private final QRCodeRepository qrCodeRepository;
    private final QRCodeService qrCodeService;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;
    private final UserRepository userRepository;

    /** Step 1: student submits an outing request. */
    public OutingResponse createOuting(String studentEmail, OutingCreateRequest request) {
        Student student = studentRepository.findByUser_Email(studentEmail)
                .orElseThrow(() -> new IllegalStateException("Student profile not found"));

        OutingRequest outing = OutingRequest.builder()
                .student(student)
                .reason(request.getReason())
                .outTime(request.getOutTime())
                .expectedReturnTime(request.getExpectedReturnTime())
                .status(OutingStatus.PENDING_PARENT)
                .build();

        outing = outingRequestRepository.save(outing);

        notificationService.notify(student.getParent(),
                "Your child " + student.getUser().getName() + " requested an outing: " + request.getReason(),
                Notification.NotificationType.OUTING_REQUEST);

        auditLogService.log("OutingRequest", outing.getId(), "CREATED", studentEmail);

        return toResponse(outing);
    }

    /** Step 2: parent approves or rejects. */
    public OutingResponse parentDecision(String parentEmail, Long outingId, boolean approved, String remarks) {
        OutingRequest outing = getOwnedByParent(outingId, parentEmail);

        if (outing.getStatus() != OutingStatus.PENDING_PARENT) {
            throw new IllegalStateException("This request is not awaiting parent approval");
        }

        recordApproval(outing, outing.getStudent().getParent(), Role.PARENT, approved, remarks);

        if (!approved) {
            outing.setStatus(OutingStatus.REJECTED);
            outingRequestRepository.save(outing);
            notifyStudent(outing, "Your parent rejected the outing request: " + outing.getReason(),
                    Notification.NotificationType.REJECTION);
            auditLogService.log("OutingRequest", outing.getId(), "PARENT_REJECTED", parentEmail);
            return toResponse(outing);
        }

        outing.setStatus(OutingStatus.PENDING_WARDEN);
        outingRequestRepository.save(outing);
        notifyStudent(outing, "Your parent approved the outing. Awaiting warden approval.",
                Notification.NotificationType.APPROVAL);
        auditLogService.log("OutingRequest", outing.getId(), "PARENT_APPROVED", parentEmail);

        return toResponse(outing);
    }

    /** Step 3: warden gives final approval or rejects. On approval, a time-bound QR code is generated. */
    public OutingResponse wardenDecision(String wardenEmail, Long outingId, boolean approved, String remarks) {
        OutingRequest outing = outingRequestRepository.findById(outingId)
                .orElseThrow(() -> new IllegalStateException("Outing request not found"));

        if (outing.getStatus() != OutingStatus.PENDING_WARDEN) {
            throw new IllegalStateException("This request is not awaiting warden approval");
        }

        User warden = userRepository.findByEmail(wardenEmail)
                .orElseThrow(() -> new IllegalStateException("Warden account not found"));

        recordApproval(outing, warden, Role.WARDEN, approved, remarks);

        if (!approved) {
            outing.setStatus(OutingStatus.REJECTED);
            outingRequestRepository.save(outing);
            notifyStudent(outing, "The warden rejected the outing request: " + outing.getReason(),
                    Notification.NotificationType.REJECTION);
            auditLogService.log("OutingRequest", outing.getId(), "WARDEN_REJECTED", wardenEmail);
            return toResponse(outing);
        }

        outing.setStatus(OutingStatus.APPROVED);
        outingRequestRepository.save(outing);

        QRCode qrCode = qrCodeService.generate(outing);

        notifyStudent(outing, "Outing fully approved! Your QR exit pass is ready.",
                Notification.NotificationType.QR_GENERATED);
        auditLogService.log("OutingRequest", outing.getId(), "WARDEN_APPROVED_QR_GENERATED", wardenEmail);

        OutingResponse response = toResponse(outing);
        response.setQrCodeValue(qrCode.getCodeValue());
        return response;
    }

    /** Called at the gate when the QR is scanned - marks the outing as completed. */
    public void markCompleted(Long outingId) {
        OutingRequest outing = outingRequestRepository.findById(outingId)
                .orElseThrow(() -> new IllegalStateException("Outing request not found"));
        outing.setActualReturnTime(LocalDateTime.now());
        outing.setStatus(OutingStatus.COMPLETED);
        outingRequestRepository.save(outing);
        auditLogService.log("OutingRequest", outing.getId(), "COMPLETED", "SYSTEM");
    }

    public List<OutingResponse> getForStudent(String studentEmail) {
        Student student = studentRepository.findByUser_Email(studentEmail)
                .orElseThrow(() -> new IllegalStateException("Student profile not found"));
        return outingRequestRepository.findByStudent_Id(student.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<OutingResponse> getForParent(String parentEmail) {
        return outingRequestRepository.findByStudent_Parent_Email(parentEmail).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<OutingResponse> getPendingForWarden() {
        return outingRequestRepository.findByStatus(OutingStatus.PENDING_WARDEN).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<OutingResponse> getAll() {
        return outingRequestRepository.findAll().stream().map(this::toResponse).toList();
    }

    // ---- helpers ----

    private OutingRequest getOwnedByParent(Long outingId, String parentEmail) {
        OutingRequest outing = outingRequestRepository.findById(outingId)
                .orElseThrow(() -> new IllegalStateException("Outing request not found"));
        if (!outing.getStudent().getParent().getEmail().equals(parentEmail)) {
            throw new IllegalStateException("You are not authorized to act on this request");
        }
        return outing;
    }

    private void recordApproval(OutingRequest outing, User approver, Role role, boolean approved, String remarks) {
        Approval approval = Approval.builder()
                .outingRequest(outing)
                .approver(approver)
                .approverRole(role)
                .approved(approved)
                .remarks(remarks)
                .build();
        approvalRepository.save(approval);
    }

    private void notifyStudent(OutingRequest outing, String message, Notification.NotificationType type) {
        notificationService.notify(outing.getStudent().getUser(), message, type);
    }

    private OutingResponse toResponse(OutingRequest outing) {
        String qrValue = qrCodeRepository.findByOutingRequest_Id(outing.getId())
                .map(QRCode::getCodeValue)
                .orElse(null);

        return OutingResponse.builder()
                .id(outing.getId())
                .studentName(outing.getStudent().getUser().getName())
                .rollNo(outing.getStudent().getRollNo())
                .reason(outing.getReason())
                .outTime(outing.getOutTime())
                .expectedReturnTime(outing.getExpectedReturnTime())
                .actualReturnTime(outing.getActualReturnTime())
                .status(outing.getStatus())
                .qrCodeValue(qrValue)
                .build();
    }
}
