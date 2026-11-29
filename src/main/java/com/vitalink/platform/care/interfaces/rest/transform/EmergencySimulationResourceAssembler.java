package com.vitalink.platform.care.interfaces.rest.transform;

import com.vitalink.platform.care.domain.model.valueobjects.EmergencySimulation;
import com.vitalink.platform.care.interfaces.rest.resources.EmergencySimulationResource;

public final class EmergencySimulationResourceAssembler {
  private EmergencySimulationResourceAssembler() {}

  public static EmergencySimulationResource toResource(EmergencySimulation value) {
    return new EmergencySimulationResource(
        value.id(), value.patientId(), value.address(), value.raisedAt(), value.status().name(), true, "REGISTERED");
  }
}
