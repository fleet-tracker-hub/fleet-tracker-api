package hub.fleettracker.shipment.controllers;

import hub.fleettracker.shipment.generated.openapi.ShipmentsApi;
import hub.fleettracker.shipment.generated.openapi.model.AssignShipmentRequest;
import hub.fleettracker.shipment.generated.openapi.model.AssignShipmentResponse;
import hub.fleettracker.shipment.generated.openapi.model.Shipment;
import hub.fleettracker.shipment.generated.openapi.model.ShipmentListResponse;
import hub.fleettracker.shipment.mapper.OpenApiMapper;
import hub.fleettracker.shipment.security.SecuritySupport;
import hub.fleettracker.shipment.service.ShipmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ShipmentController implements ShipmentsApi {

  private final ShipmentService shipmentService;
  private final OpenApiMapper mapper;

  public ShipmentController(ShipmentService shipmentService, OpenApiMapper mapper) {
    this.shipmentService = shipmentService;
    this.mapper = mapper;
  }

  @Override
  public ResponseEntity<ShipmentListResponse> listShipments(String status) {
    var body = shipmentService.listShipments(status, SecuritySupport.currentUser());
    return ResponseEntity.ok(mapper.toShipmentList(body));
  }

  @Override
  public ResponseEntity<AssignShipmentResponse> assignShipment(
      String shipmentId,
      AssignShipmentRequest assignShipmentRequest
  ) {
    var body = shipmentService.assign(
        shipmentId,
        mapper.toServiceAssignRequest(assignShipmentRequest),
        SecuritySupport.currentUser());
    return ResponseEntity.ok(mapper.toAssignResponse(body));
  }

  @Override
  public ResponseEntity<Shipment> getShipment(String shipmentId) {
    var body = shipmentService.getShipment(shipmentId, SecuritySupport.currentUser());
    return ResponseEntity.ok(mapper.toShipment(body));
  }

  @Override
  public ResponseEntity<Shipment> markShipmentEnRoute(String shipmentId) {
    var body = shipmentService.markEnRoute(shipmentId, SecuritySupport.currentUser());
    return ResponseEntity.ok(mapper.toShipment(body));
  }
}
