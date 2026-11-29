package com.vitalink.platform.care.domain.model.valueobjects;

import com.vitalink.platform.care.domain.model.aggregates.*;
import java.time.Instant;

public record EmergencySimulation(
    String id, String patientId, String address, Instant raisedAt, AlertStatus status) {
  public static EmergencySimulation from(CareAlert alert, Patient patient) {
    return new EmergencySimulation(
        alert.getId(), patient.getId(), patient.getLocation(), alert.getRaisedAt(), alert.getStatus());
  }
}
