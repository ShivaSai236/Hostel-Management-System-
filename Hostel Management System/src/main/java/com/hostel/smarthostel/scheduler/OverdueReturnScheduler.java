package com.hostel.smarthostel.scheduler;

import com.hostel.smarthostel.entity.Notification;
import com.hostel.smarthostel.entity.OutingRequest;
import com.hostel.smarthostel.entity.OutingStatus;
import com.hostel.smarthostel.entity.Role;
import com.hostel.smarthostel.repository.OutingRequestRepository;
import com.hostel.smarthostel.repository.UserRepository;
import com.hostel.smarthostel.service.AuditLogService;
import com.hostel.smarthostel.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class OverdueReturnScheduler {

    private final OutingRequestRepository outingRequestRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;

    // Runs every 5 minutes; checks approved outings whose expected return time has passed
    @Scheduled(fixedRate = 5 * 60 * 1000)
    public void flagOverdueOutings() {
        List<OutingRequest> overdueCandidates = outingRequestRepository
                .findByStatusAndExpectedReturnTimeBefore(OutingStatus.APPROVED, LocalDateTime.now());

        for (OutingRequest outing : overdueCandidates) {
            outing.setStatus(OutingStatus.OVERDUE);
            outingRequestRepository.save(outing);

            String message = outing.getStudent().getUser().getName()
                    + " has not returned by the expected time (" + outing.getExpectedReturnTime() + ")";

            notificationService.notify(outing.getStudent().getParent(), message,
                    Notification.NotificationType.OVERDUE_ALERT);

            // Notify all wardens
            userRepository.findAll().stream()
                    .filter(u -> u.getRole() == Role.WARDEN)
                    .forEach(warden -> notificationService.notify(warden, message,
                            Notification.NotificationType.OVERDUE_ALERT));

            auditLogService.log("OutingRequest", outing.getId(), "FLAGGED_OVERDUE", "SYSTEM");
        }
    }
}
