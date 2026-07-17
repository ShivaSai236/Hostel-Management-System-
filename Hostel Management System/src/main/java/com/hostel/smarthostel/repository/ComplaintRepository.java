package com.hostel.smarthostel.repository;

import com.hostel.smarthostel.entity.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    List<Complaint> findByStudent_Id(Long studentId);
}
