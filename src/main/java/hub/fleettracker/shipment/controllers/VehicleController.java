package hub.fleettracker.shipment.controllers;

import hub.fleettracker.shipment.generated.openapi.VehiclesApi;
import hub.fleettracker.shipment.generated.openapi.model.VehicleListResponse;
import hub.fleettracker.shipment.mapper.OpenApiMapper;
import hub.fleettracker.shipment.security.SecuritySupport;
import hub.fleettracker.shipment.service.ShipmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class VehicleController implements VehiclesApi {

  private final ShipmentService shipmentService;
  private final OpenApiMapper mapper;

  public VehicleController(ShipmentService shipmentService, OpenApiMapper mapper) {
    this.shipmentService = shipmentService;
    this.mapper = mapper;
  }

  @Override
  public ResponseEntity<VehicleListResponse> listVehicles(Boolean available) {
    boolean availableOnly = available != null && available;
    var body = shipmentService.listVehicles(availableOnly, SecuritySupport.currentUser());
    return ResponseEntity.ok(mapper.toVehicleList(body));
  }
}
