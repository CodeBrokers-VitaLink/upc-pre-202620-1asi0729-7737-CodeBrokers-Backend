package com.vitalink.platform.care.domain.ports;

import com.vitalink.platform.care.domain.model.aggregates.CareAlert;
import java.util.List;

public interface EmergencyAlertRepository {
  CareAlert save(CareAlert alert);
  List<CareAlert> forPatient(String patientId);
}
