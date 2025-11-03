package com.merostore.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "webhooks_audit")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WebhookAudit {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String provider;

    private String eventType;

    @Column(columnDefinition = "jsonb")
    private String payload;

    private Boolean processed = false;

    private Instant createdAt = Instant.now();
}
