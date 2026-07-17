package com.hostel.smarthostel.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "qr_codes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QRCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "outing_request_id", nullable = false, unique = true)
    private OutingRequest outingRequest;

    // Unique random token encoded inside the QR image - this, not the DB id, is what's scanned
    @Column(nullable = false, unique = true, length = 100)
    private String codeValue;

    @Column(nullable = false)
    private LocalDateTime generatedAt;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    private LocalDateTime usedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private QRStatus status = QRStatus.ACTIVE;

    public enum QRStatus {
        ACTIVE, USED, EXPIRED
    }
}
