package com.hostel.smarthostel.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String entityType; // e.g. "OutingRequest", "Complaint"

    @Column(nullable = false)
    private Long entityId;

    @Column(nullable = false)
    private String action; // e.g. "CREATED", "APPROVED", "REJECTED"

    @Column(nullable = false)
    private String performedBy; // email of the actor

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
