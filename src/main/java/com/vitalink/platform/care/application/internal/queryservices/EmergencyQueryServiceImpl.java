package com.vitalink.platform.care.application.internal.queryservices;

import com.vitalink.platform.care.application.queryservices.*;
import com.vitalink.platform.care.domain.model.queries.GetEmergencySimulationsQuery;
import com.vitalink.platform.care.domain.model.valueobjects.EmergencySimulation;
import com.vitalink.platform.care.domain.ports.EmergencyAlertRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class EmergencyQueryServiceImpl implements EmergencyQueryService {
  private final CareAccessService access;
  private final EmergencyAlertRepository emergencies;

  public EmergencyQueryServiceImpl(CareAccessService access, EmergencyAlertRepository emergencies) {
    this.access = access;
    this.emergencies = emergencies;
  }

  public List<EmergencySimulation> handle(GetEmergencySimulationsQuery query) {
    var patient = access.requirePatient(query.patientId());
    return emergencies.forPatient(patient.getId()).stream()
        .map(alert -> EmergencySimulation.from(alert, patient)).toList();
  }
}
