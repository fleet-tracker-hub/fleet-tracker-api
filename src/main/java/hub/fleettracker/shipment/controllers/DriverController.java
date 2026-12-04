package hub.fleettracker.shipment.controllers;

import hub.fleettracker.shipment.generated.openapi.DriversApi;
import hub.fleettracker.shipment.generated.openapi.model.DriverListResponse;
import hub.fleettracker.shipment.generated.openapi.model.DriverQueue;
import hub.fleettracker.shipment.mapper.OpenApiMapper;
import hub.fleettracker.shipment.security.SecuritySupport;
import hub.fleettracker.shipment.service.ShipmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DriverController implements DriversApi {

  private final ShipmentService shipmentService;
  private final OpenApiMapper mapper;

  public DriverController(ShipmentService shipmentService, OpenApiMapper mapper) {
    this.shipmentService = shipmentService;
    this.mapper = mapper;
  }

  @Override
  public ResponseEntity<DriverListResponse> listDrivers(Boolean available) {
    boolean availableOnly = available != null && available;
    var body = shipmentService.listDrivers(availableOnly, SecuritySupport.currentUser());
    return ResponseEntity.ok(mapper.toDriverList(body));
  }

  @Override
  public ResponseEntity<DriverQueue> getMyDriverQueue() {
    var body = shipmentService.driverQueue(SecuritySupport.currentUser());
    return ResponseEntity.ok(mapper.toDriverQueue(body));
  }
}
