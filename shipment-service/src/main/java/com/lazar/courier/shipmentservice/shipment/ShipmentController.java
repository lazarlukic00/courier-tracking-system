package com.lazar.courier.shipmentservice.shipment;

import com.lazar.courier.shipmentservice.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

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

    @Operation(summary = "List your shipments, newest first, optionally filtered by creation date")
    @GetMapping
    @PreAuthorize("hasRole('SENDER')")
    public List<ShipmentSummaryResponse> mySenderShipments(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return shipmentService.findSenderShipments(currentUser.userId(), from, to);
    }

    @Operation(summary = "Get details and full history of one of your shipments")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SENDER')")
    public ShipmentResponse getSenderShipment(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                              @PathVariable Long id) {
        return shipmentService.getSenderShipment(currentUser.userId(), id);
    }

    @Operation(summary = "Cancel one of your shipments before the courier picks it up")
    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('SENDER')")
    public ShipmentResponse cancelSenderShipment(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                                 @PathVariable Long id) {
        return shipmentService.cancelSenderShipment(currentUser.userId(), id);
    }
}