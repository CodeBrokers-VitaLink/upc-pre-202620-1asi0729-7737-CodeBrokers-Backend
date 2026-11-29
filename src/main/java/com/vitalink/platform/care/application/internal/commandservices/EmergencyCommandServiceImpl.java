package com.vitalink.platform.care.application.internal.commandservices;

import com.vitalink.platform.care.application.commandservices.EmergencyCommandService;
import com.vitalink.platform.care.application.queryservices.CareAccessService;
import com.vitalink.platform.care.domain.model.aggregates.CareAlert;
import com.vitalink.platform.care.domain.model.commands.CreateEmergencySimulationCommand;
import com.vitalink.platform.care.domain.model.valueobjects.*;
import com.vitalink.platform.care.domain.ports.*;
import com.vitalink.platform.shared.domain.model.exceptions.BusinessException;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EmergencyCommandServiceImpl implements EmergencyCommandService {
  private final CareAccessService access;
  private final PatientReviewRepository patients;
  private final EmergencyAlertRepository emergencies;

  public EmergencyCommandServiceImpl(
      CareAccessService access, PatientReviewRepository patients, EmergencyAlertRepository emergencies) {
    this.access = access;
    this.patients = patients;
    this.emergencies = emergencies;
  }

  public EmergencySimulation handle(CreateEmergencySimulationCommand command) {
    access.requirePatient(command.patientId());
    var patient = patients.lockPatient(command.patientId());
    BusinessException.require(access.visible(patient), 404, "Paciente no encontrado.");
    BusinessException.require(emergencies.forPatient(patient.getId()).stream()
        .noneMatch(alert -> alert.getStatus() != AlertStatus.ATTENDED),
        409, "Ya existe una emergencia de demostración activa para este paciente.");
    var alert = emergencies.save(CareAlert.simulatedEmergency("A-" + UUID.randomUUID(), patient));
    return EmergencySimulation.from(alert, patient);
  }
}
