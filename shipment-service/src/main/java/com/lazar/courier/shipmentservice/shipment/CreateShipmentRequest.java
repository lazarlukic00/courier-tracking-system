package com.lazar.courier.shipmentservice.shipment;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateShipmentRequest(
        @NotBlank @Size(max = 255)
        String recipientName,

        @NotBlank @Pattern(regexp = "^\\+?[0-9 ]{6,20}$", message = "must be a valid phone number")
        String recipientPhone,

        @NotBlank @Size(max = 500)
        String recipientAddress,

        @NotNull @DecimalMin("-90.0") @DecimalMax("90.0")
        Double recipientLat,

        @NotNull @DecimalMin("-180.0") @DecimalMax("180.0")
        Double recipientLng,

        @NotNull @DecimalMin("0.01") @DecimalMax("1000.00") @Digits(integer = 4, fraction = 2)
        BigDecimal weightKg,

        @Size(max = 500)
        String note
) {
}