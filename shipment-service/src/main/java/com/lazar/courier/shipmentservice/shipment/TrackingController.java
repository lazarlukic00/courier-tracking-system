package com.lazar.courier.shipmentservice.shipment;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/track")
@Tag(name = "Public tracking", description = "Track a shipment by its tracking number, no login required")
@SecurityRequirements
public class TrackingController {

    private final ShipmentService shipmentService;

    public TrackingController(ShipmentService shipmentService) {
        this.shipmentService = shipmentService;
    }

    @Operation(summary = "Get the status and history of a shipment")
    @GetMapping("/{trackingNumber}")
    public TrackingResponse track(@PathVariable String trackingNumber) {
        return shipmentService.track(trackingNumber);
    }
}