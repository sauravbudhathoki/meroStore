package com.merostore.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "payments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Payment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;

    private String provider;

    private String providerPaymentId;

    private Long amountCents;

    private String currency;

    @Column(columnDefinition = "text")
    private String status;

    @Column(columnDefinition = "jsonb")
    private String rawResponse;

    private Instant createdAt = Instant.now();
}
