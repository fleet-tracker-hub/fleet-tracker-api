package hub.fleettracker.shipment.web;

import hub.fleettracker.shipment.security.SecuritySupport;
import hub.fleettracker.shipment.service.ShipmentService;
import hub.fleettracker.shipment.web.dto.ItemListResponse;
import hub.fleettracker.shipment.web.dto.VehicleResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/vehicles")
public class VehicleController {

  private final ShipmentService shipmentService;

  public VehicleController(ShipmentService shipmentService) {
    this.shipmentService = shipmentService;
  }

  @GetMapping
  ItemListResponse<VehicleResponse> list(
      @RequestParam(name = "available", defaultValue = "false") boolean available
  ) {
    return shipmentService.listVehicles(available, SecuritySupport.currentUser());
  }
}
