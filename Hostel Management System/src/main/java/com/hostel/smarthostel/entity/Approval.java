package com.hostel.smarthostel.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "approvals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Approval {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "outing_request_id", nullable = false)
    private OutingRequest outingRequest;

    @ManyToOne
    @JoinColumn(name = "approver_id", nullable = false)
    private User approver;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role approverRole; // PARENT or WARDEN

    @Column(nullable = false)
    private boolean approved;

    @Column(length = 500)
    private String remarks;

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime decidedAt = LocalDateTime.now();
}
