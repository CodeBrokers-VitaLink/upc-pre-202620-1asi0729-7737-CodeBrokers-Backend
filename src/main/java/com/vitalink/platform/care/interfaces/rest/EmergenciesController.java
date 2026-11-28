package com.vitalink.platform.care.interfaces.rest;

import com.vitalink.platform.care.application.commandservices.EmergencyCommandService;
import com.vitalink.platform.care.application.queryservices.EmergencyQueryService;
import com.vitalink.platform.care.domain.model.commands.CreateEmergencySimulationCommand;
import com.vitalink.platform.care.domain.model.queries.GetEmergencySimulationsQuery;
import com.vitalink.platform.care.interfaces.rest.resources.EmergencySimulationResource;
import com.vitalink.platform.care.interfaces.rest.transform.EmergencySimulationResourceAssembler;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/patients/{patientId}/emergencies")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Emergency simulations")
public class EmergenciesController {
  private final EmergencyCommandService commands;
  private final EmergencyQueryService queries;

  public EmergenciesController(EmergencyCommandService commands, EmergencyQueryService queries) {
    this.commands = commands;
    this.queries = queries;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public EmergencySimulationResource create(@PathVariable String patientId) {
    return EmergencySimulationResourceAssembler.toResource(
        commands.handle(new CreateEmergencySimulationCommand(patientId)));
  }

  @GetMapping
  public List<EmergencySimulationResource> list(@PathVariable String patientId) {
    return queries.handle(new GetEmergencySimulationsQuery(patientId)).stream()
        .map(EmergencySimulationResourceAssembler::toResource).toList();
  }
}
