package com.lazar.courier.shipmentservice.shipment;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record ShipmentResponse(
        Long id,
        String trackingNumber,
        String recipientName,
        String recipientPhone,
        String recipientAddress,
        double recipientLat,
        double recipientLng,
        BigDecimal weightKg,
        String note,
        ShipmentStatus status,
        int deliveryAttempts,
        Instant createdAt,
        List<ShipmentEventResponse> history
) {
    public static ShipmentResponse from(Shipment shipment) {
        return new ShipmentResponse(
                shipment.getId(),
                shipment.getTrackingNumber(),
                shipment.getRecipientName(),
                shipment.getRecipientPhone(),
                shipment.getRecipientAddress(),
                shipment.getRecipientLat(),
                shipment.getRecipientLng(),
                shipment.getWeightKg(),
                shipment.getNote(),
                shipment.getStatus(),
                shipment.getDeliveryAttempts(),
                shipment.getCreatedAt(),
                shipment.getEvents().stream().map(ShipmentEventResponse::from).toList()
        );
    }
}