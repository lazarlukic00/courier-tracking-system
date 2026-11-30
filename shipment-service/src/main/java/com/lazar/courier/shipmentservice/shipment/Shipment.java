package com.lazar.courier.shipmentservice.shipment;

import com.lazar.courier.shipmentservice.common.ConflictException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static com.lazar.courier.shipmentservice.shipment.ShipmentStatus.*;

@Entity
@Table(name = "shipments")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Shipment {

    public static final int MAX_DELIVERY_ATTEMPTS = 3;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tracking_number", nullable = false, unique = true, updatable = false)
    private String trackingNumber;

    @Column(name = "sender_id", nullable = false, updatable = false)
    private Long senderId;

    @Column(name = "recipient_name", nullable = false)
    private String recipientName;

    @Column(name = "recipient_phone", nullable = false)
    private String recipientPhone;

    @Column(name = "recipient_address", nullable = false)
    private String recipientAddress;

    @Column(name = "recipient_lat", nullable = false)
    private double recipientLat;

    @Column(name = "recipient_lng", nullable = false)
    private double recipientLng;

    @Column(name = "weight_kg", nullable = false, precision = 6, scale = 2)
    private BigDecimal weightKg;

    private String note;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ShipmentStatus status;

    @Column(name = "courier_id")
    private Long courierId;

    @Column(name = "delivery_attempts", nullable = false)
    private int deliveryAttempts;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Version
    private Long version;

    @OneToMany(mappedBy = "shipment", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("occurredAt ASC, id ASC")
    private List<ShipmentEvent> events = new ArrayList<>();

    public Shipment(String trackingNumber, Long senderId,
                    String recipientName, String recipientPhone, String recipientAddress,
                    double recipientLat, double recipientLng,
                    BigDecimal weightKg, String note) {
        this.trackingNumber = trackingNumber;
        this.senderId = senderId;
        this.recipientName = recipientName;
        this.recipientPhone = recipientPhone;
        this.recipientAddress = recipientAddress;
        this.recipientLat = recipientLat;
        this.recipientLng = recipientLng;
        this.weightKg = weightKg;
        this.note = note;
        this.status = CREATED;
        this.createdAt = Instant.now();
        addEvent("Shipment created");
    }

    // ---------- status transitions (see docs/diagrams/state-diagram) ----------

    public void assignCourier(Long courierId, String courierName) {
        requireStatus("assign a courier to", CREATED, ASSIGNED);
        this.courierId = courierId;
        changeStatus(ASSIGNED, "Assigned to courier " + courierName);
    }

    public void markPickedUp() {
        requireStatus("pick up", ASSIGNED);
        changeStatus(PICKED_UP, "Picked up by courier");
    }

    public void markOutForDelivery() {
        requireStatus("start delivery of", PICKED_UP);
        changeStatus(OUT_FOR_DELIVERY, "Out for delivery");
    }

    public void markDelivered() {
        requireStatus("deliver", OUT_FOR_DELIVERY);
        changeStatus(DELIVERED, "Delivered to recipient");
    }

    public void registerFailedAttempt(String reason) {
        requireStatus("register a failed delivery for", OUT_FOR_DELIVERY);
        deliveryAttempts++;
        if (deliveryAttempts >= MAX_DELIVERY_ATTEMPTS) {
            changeStatus(RETURNED, "Delivery failed (" + reason + "), returned to sender after "
                    + deliveryAttempts + " attempts");
        } else {
            changeStatus(PICKED_UP, "Delivery failed (" + reason + "), next attempt scheduled");
        }
    }

    public void cancel() {
        requireStatus("cancel", CREATED, ASSIGNED);
        changeStatus(CANCELLED, "Cancelled by sender");
    }

    public List<ShipmentEvent> getEvents() {
        return Collections.unmodifiableList(events);
    }

    // ---------- helpers ----------

    private void requireStatus(String action, ShipmentStatus... allowed) {
        if (!Set.of(allowed).contains(status)) {
            throw new ConflictException("Cannot " + action + " shipment in status " + status);
        }
    }

    private void changeStatus(ShipmentStatus newStatus, String description) {
        this.status = newStatus;
        addEvent(description);
    }

    private void addEvent(String description) {
        events.add(new ShipmentEvent(this, status, description));
    }
}