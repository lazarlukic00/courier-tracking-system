package com.lazar.courier.shipmentservice.shipment;

import java.util.List;

public record TrackingResponse(
        String trackingNumber,
        ShipmentStatus status,
        List<ShipmentEventResponse> history
) {
    public static TrackingResponse from(Shipment shipment) {
        return new TrackingResponse(
                shipment.getTrackingNumber(),
                shipment.getStatus(),
                shipment.getEvents().stream().map(ShipmentEventResponse::from).toList()
        );
    }
}