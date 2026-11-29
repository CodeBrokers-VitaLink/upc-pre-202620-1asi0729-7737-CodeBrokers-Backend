package com.vitalink.platform.care.application.queryservices;

import com.vitalink.platform.care.domain.model.queries.GetEmergencySimulationsQuery;
import com.vitalink.platform.care.domain.model.valueobjects.EmergencySimulation;
import java.util.List;

public interface EmergencyQueryService {
  List<EmergencySimulation> handle(GetEmergencySimulationsQuery query);
}
