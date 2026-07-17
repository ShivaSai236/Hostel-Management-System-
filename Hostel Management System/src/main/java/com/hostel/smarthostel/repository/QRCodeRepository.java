package com.hostel.smarthostel.repository;

import com.hostel.smarthostel.entity.QRCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface QRCodeRepository extends JpaRepository<QRCode, Long> {
    Optional<QRCode> findByCodeValue(String codeValue);
    Optional<QRCode> findByOutingRequest_Id(Long outingRequestId);
}
