package hub.fleettracker.shipment.controllers;

import hub.fleettracker.shipment.generated.openapi.model.Address;
import hub.fleettracker.shipment.generated.openapi.model.AssignShipmentResponse;
import hub.fleettracker.shipment.generated.openapi.model.Assignment;
import hub.fleettracker.shipment.generated.openapi.model.Driver;
import hub.fleettracker.shipment.generated.openapi.model.DriverListResponse;
import hub.fleettracker.shipment.generated.openapi.model.DriverQueue;
import hub.fleettracker.shipment.generated.openapi.model.DriverQueueSnippet;
import hub.fleettracker.shipment.generated.openapi.model.QueueItem;
import hub.fleettracker.shipment.generated.openapi.model.Shipment;
import hub.fleettracker.shipment.generated.openapi.model.ShipmentListResponse;
import hub.fleettracker.shipment.generated.openapi.model.ShipmentStatus;
import hub.fleettracker.shipment.generated.openapi.model.Vehicle;
import hub.fleettracker.shipment.generated.openapi.model.VehicleListResponse;
import hub.fleettracker.shipment.web.dto.AddressDto;
import hub.fleettracker.shipment.web.dto.AssignmentResponse;
import hub.fleettracker.shipment.web.dto.DriverQueueResponse;
import hub.fleettracker.shipment.web.dto.DriverResponse;
import hub.fleettracker.shipment.web.dto.ItemListResponse;
import hub.fleettracker.shipment.web.dto.QueueItemResponse;
import hub.fleettracker.shipment.web.dto.ShipmentResponse;
import hub.fleettracker.shipment.web.dto.VehicleResponse;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.springframework.stereotype.Component;

@Component
public class OpenApiMapper {

  public ShipmentListResponse toShipmentList(ItemListResponse<ShipmentResponse> list) {
    return new ShipmentListResponse().items(list.items().stream().map(this::toShipment).toList());
  }

  public Shipment toShipment(ShipmentResponse dto) {
    Shipment shipment = new Shipment()
        .id(dto.id())
        .pickupAddress(toAddress(dto.pickupAddress()))
        .pickupArea(dto.pickupArea())
        .dropoffAddress(toAddress(dto.dropoffAddress()))
        .dropoffArea(dto.dropoffArea())
        .windowStart(dto.windowStart())
        .windowEnd(dto.windowEnd())
        .notes(dto.notes())
        .status(ShipmentStatus.fromValue(dto.status()))
        .assignedDriverId(dto.assignedDriverId())
        .assignedVehicleId(dto.assignedVehicleId());
    if (dto.assignment() != null) {
      shipment.assignment(toAssignment(dto.assignment()));
    }
    if (dto.queue() != null) {
      shipment.queue(toQueueSnippet(dto.queue()));
    }
    return shipment;
  }

  public AssignShipmentResponse toAssignResponse(
      hub.fleettracker.shipment.web.dto.AssignShipmentResponse dto
  ) {
    return new AssignShipmentResponse()
        .id(dto.id())
        .pickupAddress(toAddress(dto.pickupAddress()))
        .pickupArea(dto.pickupArea())
        .dropoffAddress(toAddress(dto.dropoffAddress()))
        .dropoffArea(dto.dropoffArea())
        .windowStart(dto.windowStart())
        .windowEnd(dto.windowEnd())
        .notes(dto.notes())
        .status(ShipmentStatus.fromValue(dto.status()))
        .assignedDriverId(dto.assignedDriverId())
        .assignedVehicleId(dto.assignedVehicleId())
        .assignment(toAssignment(dto.assignment()))
        .queue(toQueueSnippet(dto.queue()));
  }

  public DriverListResponse toDriverList(ItemListResponse<DriverResponse> list) {
    return new DriverListResponse().items(list.items().stream().map(this::toDriver).toList());
  }

  public VehicleListResponse toVehicleList(ItemListResponse<VehicleResponse> list) {
    return new VehicleListResponse().items(list.items().stream().map(this::toVehicle).toList());
  }

  public DriverQueue toDriverQueue(DriverQueueResponse dto) {
    return new DriverQueue()
        .driverId(dto.driverId())
        .generatedAt(OffsetDateTime.ofInstant(dto.generatedAt(), ZoneOffset.UTC))
        .items(dto.items().stream().map(this::toQueueItem).toList());
  }

  public hub.fleettracker.shipment.web.dto.AssignShipmentRequest toServiceAssignRequest(
      hub.fleettracker.shipment.generated.openapi.model.AssignShipmentRequest request
  ) {
    return new hub.fleettracker.shipment.web.dto.AssignShipmentRequest(
        request.getDriverId(),
        request.getVehicleId(),
        request.getNotes());
  }

  private Address toAddress(AddressDto dto) {
    return new Address()
        .line1(dto.line1())
        .city(dto.city())
        .state(dto.state())
        .postalCode(dto.postalCode());
  }

  private Assignment toAssignment(AssignmentResponse dto) {
    return new Assignment()
        .vehicleId(dto.vehicleId())
        .driverId(dto.driverId())
        .assignedAt(OffsetDateTime.ofInstant(dto.assignedAt(), ZoneOffset.UTC))
        .assignedById(dto.assignedById());
  }

  private DriverQueueSnippet toQueueSnippet(
      hub.fleettracker.shipment.web.dto.AssignShipmentResponse.DriverQueueSnippet dto
  ) {
    return new DriverQueueSnippet()
        .driverId(dto.driverId())
        .position(dto.position())
        .items(dto.items().stream().map(this::toQueueItem).toList());
  }

  private QueueItem toQueueItem(QueueItemResponse dto) {
    return new QueueItem()
        .id(dto.id())
        .sequence(dto.sequence())
        .status(ShipmentStatus.fromValue(dto.status()))
        .pickupArea(dto.pickupArea())
        .dropoffArea(dto.dropoffArea())
        .windowStart(dto.windowStart())
        .windowEnd(dto.windowEnd())
        .assignedVehicleId(dto.assignedVehicleId());
  }

  private Driver toDriver(DriverResponse dto) {
    return new Driver().id(dto.id()).name(dto.name()).available(dto.available());
  }

  private Vehicle toVehicle(VehicleResponse dto) {
    return new Vehicle()
        .id(dto.id())
        .name(dto.name())
        .kind(Vehicle.KindEnum.fromValue(dto.kind()))
        .available(dto.available());
  }
}
