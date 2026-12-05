package com.lazar.courier.shipmentservice.shipment;

import java.time.Instant;

public record ShipmentSummaryResponse(
        Long id,
        String trackingNumber,
        String recipientName,
        ShipmentStatus status,
        Instant createdAt
) {
    public static ShipmentSummaryResponse from(Shipment shipment) {
        return new ShipmentSummaryResponse(
                shipment.getId(),
                shipment.getTrackingNumber(),
                shipment.getRecipientName(),
                shipment.getStatus(),
                shipment.getCreatedAt()
        );
    }
}