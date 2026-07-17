package com.hostel.smarthostel.repository;

import com.hostel.smarthostel.entity.OutingRequest;
import com.hostel.smarthostel.entity.OutingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface OutingRequestRepository extends JpaRepository<OutingRequest, Long> {
    List<OutingRequest> findByStudent_Id(Long studentId);
    List<OutingRequest> findByStudent_Parent_Email(String parentEmail);
    List<OutingRequest> findByStatus(OutingStatus status);
    List<OutingRequest> findByStatusAndExpectedReturnTimeBefore(OutingStatus status, LocalDateTime time);
}
