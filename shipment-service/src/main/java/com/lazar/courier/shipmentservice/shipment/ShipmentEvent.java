package com.lazar.courier.shipmentservice.shipment;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "shipment_events")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShipmentEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shipment_id")
    private Shipment shipment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ShipmentStatus status;

    private String description;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    ShipmentEvent(Shipment shipment, ShipmentStatus status, String description) {
        this.shipment = shipment;
        this.status = status;
        this.description = description;
        this.occurredAt = Instant.now();
    }
}