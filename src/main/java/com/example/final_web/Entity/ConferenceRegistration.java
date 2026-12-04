package com.example.final_web.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "conference_registrations",
        uniqueConstraints = @UniqueConstraint(columnNames = {"conference_id", "user_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConferenceRegistration {

    public static final String STATUS_REGISTER = "Đăng ký";
    public static final String STATUS_REGISTERED = "Đã đăng ký";
    public static final String STATUS_REJECTED = "Từ chối";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "registration_id")
    private Integer registrationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conference_id", nullable = false)
    private InternationalConference conference;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private String status = STATUS_REGISTERED;

    @Column(name = "registered_at", nullable = false)
    private LocalDateTime registeredAt;

    @PrePersist
    protected void onCreate() {
        if (this.registeredAt == null) {
            this.registeredAt = LocalDateTime.now();
        }
        if (this.status == null || this.status.isBlank()) {
            this.status = STATUS_REGISTERED;
        }
    }
}
