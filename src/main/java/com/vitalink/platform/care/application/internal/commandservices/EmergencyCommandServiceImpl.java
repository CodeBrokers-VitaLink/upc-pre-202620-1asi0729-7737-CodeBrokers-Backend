package com.vitalink.platform.care.application.internal.commandservices;

import com.vitalink.platform.care.application.commandservices.EmergencyCommandService;
import com.vitalink.platform.care.application.queryservices.CareAccessService;
import com.vitalink.platform.care.application.queryservices.CareQueryService;
import com.vitalink.platform.care.domain.services.ClinicalUrgency;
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
  private final CareQueryService queries;
  private final CareAccessService access;
  private final PatientReviewRepository patients;
  private final EmergencyAlertRepository emergencies;

  public EmergencyCommandServiceImpl(
      CareAccessService access, PatientReviewRepository patients, EmergencyAlertRepository emergencies,
      CareQueryService queries) {
    this.queries = queries;
    this.access = access;
    this.patients = patients;
    this.emergencies = emergencies;
  }

  public EmergencySimulation handle(CreateEmergencySimulationCommand command) {
    access.requireDoctor();
    access.requirePatient(command.patientId());
    var patient = patients.lockPatient(command.patientId());
    BusinessException.require(access.visible(patient), 404, "Paciente no encontrado.");
    BusinessException.require(ClinicalUrgency.requiresImmediateReview(
        patient, queries.records(), queries.ranges(), queries.alerts()),
        409, "La solicitud requiere un estado crítico o una alerta de atención inmediata.");
    BusinessException.require(emergencies.forPatient(patient.getId()).stream()
        .noneMatch(alert -> alert.getStatus() != AlertStatus.ATTENDED),
        409, "Ya existe una solicitud de ambulancia activa para este paciente.");
    var alert = emergencies.save(CareAlert.ambulanceRequest("A-" + UUID.randomUUID(), patient));
    return EmergencySimulation.from(alert, patient);
  }
}
