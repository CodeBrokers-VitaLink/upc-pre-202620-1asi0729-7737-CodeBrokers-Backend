package com.vitalink.platform.care.interfaces.rest.resources;

import java.time.Instant;

public record EmergencySimulationResource(
    String id, String patientId, String address, Instant raisedAt, String status, boolean simulation, String dispatchStatus) {}
