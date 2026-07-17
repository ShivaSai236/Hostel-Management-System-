package com.hostel.smarthostel.repository;

import com.hostel.smarthostel.entity.Approval;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApprovalRepository extends JpaRepository<Approval, Long> {
    List<Approval> findByOutingRequest_Id(Long outingRequestId);
}
