package com.vitalink.platform.care.application.commandservices;

import com.vitalink.platform.care.domain.model.commands.CreateEmergencySimulationCommand;
import com.vitalink.platform.care.domain.model.valueobjects.EmergencySimulation;

public interface EmergencyCommandService {
  EmergencySimulation handle(CreateEmergencySimulationCommand command);
}
