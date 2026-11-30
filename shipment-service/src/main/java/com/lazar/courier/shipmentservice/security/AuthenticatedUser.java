package com.lazar.courier.shipmentservice.security;

public record AuthenticatedUser(Long userId, String email, String role) {

}
