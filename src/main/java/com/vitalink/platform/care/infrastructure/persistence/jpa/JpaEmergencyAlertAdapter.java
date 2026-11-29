package com.vitalink.platform.care.infrastructure.persistence.jpa;

import com.vitalink.platform.care.domain.model.aggregates.CareAlert;
import com.vitalink.platform.care.domain.ports.EmergencyAlertRepository;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class JpaEmergencyAlertAdapter implements EmergencyAlertRepository {
  private final CareAlertRepository alerts;

  public JpaEmergencyAlertAdapter(CareAlertRepository alerts) { this.alerts = alerts; }

  public CareAlert save(CareAlert alert) { return alerts.save(alert); }

  public List<CareAlert> forPatient(String id) {
    return alerts.findAllByPatientId(id).stream().filter(CareAlert::isAmbulanceRequest)
        .sorted(java.util.Comparator.comparing(CareAlert::getRaisedAt).reversed()).toList();
  }
}
