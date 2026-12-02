package com.lazar.courier.shipmentservice.shipment;

import com.lazar.courier.shipmentservice.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/shipments")
@Tag(name = "Shipments", description = "Create and manage your shipments")
public class ShipmentController {

    private final ShipmentService shipmentService;

    public ShipmentController(ShipmentService shipmentService) {
        this.shipmentService = shipmentService;
    }

    @Operation(summary = "Create a new shipment")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SENDER')")
    public ShipmentResponse create(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                   @Valid @RequestBody CreateShipmentRequest request) {
        return shipmentService.create(currentUser.userId(), request);
    }
}