package hub.fleettracker.shipment.service;

import hub.fleettracker.shipment.domain.Assignment;
import hub.fleettracker.shipment.domain.Shipment;
import hub.fleettracker.shipment.domain.ShipmentStatus;
import hub.fleettracker.shipment.repository.ShipmentRepository;
import hub.fleettracker.shipment.security.DemoUsers;
import hub.fleettracker.shipment.security.FleetUser;
import hub.fleettracker.shipment.web.dto.AddressDto;
import hub.fleettracker.shipment.web.dto.AssignShipmentRequest;
import hub.fleettracker.shipment.web.dto.AssignShipmentResponse;
import hub.fleettracker.shipment.web.dto.AssignmentResponse;
import hub.fleettracker.shipment.web.dto.DriverQueueResponse;
import hub.fleettracker.shipment.web.dto.DriverResponse;
import hub.fleettracker.shipment.web.dto.ItemListResponse;
import hub.fleettracker.shipment.web.dto.QueueItemResponse;
import hub.fleettracker.shipment.web.dto.ShipmentResponse;
import hub.fleettracker.shipment.web.dto.VehicleResponse;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ShipmentService {

  private final ShipmentRepository repository;
  private final FleetCatalog catalog;
  private final Clock clock;

  public ShipmentService(ShipmentRepository repository, FleetCatalog catalog, Clock clock) {
    this.repository = repository;
    this.catalog = catalog;
    this.clock = clock;
  }

  public ItemListResponse<ShipmentResponse> listShipments(String status, FleetUser caller) {
    requireManager(caller);
    ShipmentStatus parsed = parseStatus(status);
    List<ShipmentResponse> items = repository.findByStatus(parsed).stream()
        .map(this::toShipmentResponse)
        .toList();
    return new ItemListResponse<>(items);
  }

  public ItemListResponse<DriverResponse> listDrivers(boolean availableOnly, FleetUser caller) {
    requireManager(caller);
    List<DriverResponse> items = catalog.drivers(availableOnly).stream()
        .map(driver -> new DriverResponse(driver.id(), driver.name(), driver.available()))
        .toList();
    return new ItemListResponse<>(items);
  }

  public ItemListResponse<VehicleResponse> listVehicles(boolean availableOnly, FleetUser caller) {
    requireManager(caller);
    List<VehicleResponse> items = catalog.vehicles(availableOnly).stream()
        .map(vehicle -> new VehicleResponse(
            vehicle.id(), vehicle.name(), vehicle.kind(), vehicle.available()))
        .toList();
    return new ItemListResponse<>(items);
  }

  public AssignShipmentResponse assign(String shipmentId, AssignShipmentRequest request, FleetUser caller) {
    requireManager(caller);
    requireKnownDriver(request.driverId());
    if (!catalog.isKnownVehicle(request.vehicleId())) {
      throw new IllegalArgumentException("Unknown vehicle id: " + request.vehicleId());
    }

    Shipment shipment = requireShipment(shipmentId);
    if (shipment.status() != ShipmentStatus.unassigned) {
      throw new ShipmentConflictException(
          shipment.id(),
          "ALREADY_ASSIGNED",
          "Shipment " + shipment.id() + " is " + shipment.status().name() + " and cannot be assigned again.");
    }
    Assignment assignment = new Assignment(
        request.vehicleId(),
        request.driverId(),
        Instant.now(clock),
        caller.id());
    shipment.assign(assignment, request.notes());
    repository.save(shipment);

    List<QueueItemResponse> queueItems = queueItemsForDriver(request.driverId());
    int position = queueItems.stream()
        .filter(item -> item.id().equals(shipmentId))
        .map(QueueItemResponse::sequence)
        .findFirst()
        .orElse(1);

    return toAssignResponse(
        shipment,
        new AssignShipmentResponse.DriverQueueSnippet(request.driverId(), position, queueItems));
  }

  public ShipmentResponse getShipment(String shipmentId, FleetUser caller) {
    Shipment shipment = requireShipment(shipmentId);
    assertCanReadOrMutate(shipment, caller, "retrieve");
    return toShipmentResponse(shipment);
  }

  public ShipmentResponse markEnRoute(String shipmentId, FleetUser caller) {
    Shipment shipment = requireShipment(shipmentId);
    assertCanReadOrMutate(shipment, caller, "mutate");
    if (shipment.status() == ShipmentStatus.en_route) {
      return toShipmentResponse(shipment);
    }
    if (shipment.status() != ShipmentStatus.assigned) {
      throw new ShipmentConflictException(
          shipment.id(),
          "INVALID_STATUS_TRANSITION",
          "Shipment " + shipment.id() + " is " + shipment.status().name()
              + "; only assigned shipments can be marked en_route.");
    }
    shipment.markEnRoute();
    repository.save(shipment);
    return toShipmentResponse(shipment);
  }

  public DriverQueueResponse driverQueue(FleetUser caller) {
    requireDriver(caller);
    List<QueueItemResponse> items = queueItemsForDriver(caller.id());
    return new DriverQueueResponse(caller.id(), Instant.now(clock), items);
  }

  private void assertCanReadOrMutate(Shipment shipment, FleetUser caller, String action) {
    if (caller.isManager()) {
      return;
    }
    if (caller.isDriver() && shipment.isAssignedTo(caller.id())) {
      return;
    }
    UUID assignedDriver = shipment.assignment() == null ? null : shipment.assignment().driverId();
    String verb = "retrieve".equals(action) ? "retrieve" : "mutate";
    if (caller.isDriver()) {
      throw new AssignmentNotPermittedException(
          shipment.id(),
          caller.id(),
          caller.roles(),
          assignedDriver,
          "NOT_ASSIGNED_DRIVER",
          "Caller is authenticated as a driver but is not assigned to shipment "
              + shipment.id()
              + " and cannot "
              + verb
              + " it.");
    }
    throw new AssignmentNotPermittedException(
        shipment.id(),
        caller.id(),
        caller.roles(),
        assignedDriver,
        "FORBIDDEN_ROLE",
        "Caller roles " + caller.roles() + " cannot " + verb + " shipment " + shipment.id() + ".");
  }

  private void requireDriver(FleetUser caller) {
    if (!caller.isDriver()) {
      throw new AssignmentNotPermittedException(
          null,
          caller.id(),
          caller.roles(),
          null,
          "DRIVER_REQUIRED",
          "Only a driver may access the driver queue.");
    }
  }

  private void requireManager(FleetUser caller) {
    if (!caller.isManager()) {
      throw new AssignmentNotPermittedException(
          null,
          caller.id(),
          caller.roles(),
          null,
          "MANAGER_REQUIRED",
          "Only a manager may perform this action.");
    }
  }

  private void requireKnownDriver(UUID driverId) {
    DemoUsers.find(driverId)
        .filter(FleetUser::isDriver)
        .orElseThrow(() -> new IllegalArgumentException("Unknown driver id: " + driverId));
  }

  private Shipment requireShipment(String shipmentId) {
    return repository.findById(shipmentId)
        .orElseThrow(() -> new ShipmentNotFoundException(shipmentId));
  }

  private static ShipmentStatus parseStatus(String status) {
    if (status == null || status.isBlank()) {
      throw new IllegalArgumentException("Query parameter status is required");
    }
    try {
      return ShipmentStatus.valueOf(status);
    } catch (IllegalArgumentException ex) {
      throw new IllegalArgumentException("Unknown status: " + status);
    }
  }

  private List<QueueItemResponse> queueItemsForDriver(UUID driverId) {
    List<Shipment> assigned = new ArrayList<>(repository.findByDriver(driverId));
    List<QueueItemResponse> items = new ArrayList<>();
    int sequence = 1;
    for (Shipment shipment : assigned) {
      items.add(new QueueItemResponse(
          shipment.id(),
          sequence++,
          shipment.status().name(),
          shipment.pickupArea(),
          shipment.dropoffArea(),
          shipment.windowStart(),
          shipment.windowEnd(),
          shipment.assignment() == null ? null : shipment.assignment().vehicleId()));
    }
    return items;
  }

  private AssignmentResponse toAssignmentResponse(Assignment assignment) {
    return new AssignmentResponse(
        assignment.vehicleId(),
        assignment.driverId(),
        assignment.assignedAt(),
        assignment.assignedById());
  }

  private ShipmentResponse toShipmentResponse(Shipment shipment) {
    AssignmentResponse assignment = shipment.assignment() == null
        ? null
        : toAssignmentResponse(shipment.assignment());
    UUID assignedDriverId = shipment.assignment() == null ? null : shipment.assignment().driverId();
    String assignedVehicleId = shipment.assignment() == null ? null : shipment.assignment().vehicleId();
    return new ShipmentResponse(
        shipment.id(),
        AddressDto.from(shipment.pickupAddress()),
        shipment.pickupArea(),
        AddressDto.from(shipment.dropoffAddress()),
        shipment.dropoffArea(),
        shipment.windowStart(),
        shipment.windowEnd(),
        shipment.notes(),
        shipment.status().name(),
        assignedDriverId,
        assignedVehicleId,
        assignment,
        null);
  }

  private AssignShipmentResponse toAssignResponse(
      Shipment shipment,
      AssignShipmentResponse.DriverQueueSnippet queue
  ) {
    AssignmentResponse assignment = toAssignmentResponse(shipment.assignment());
    return new AssignShipmentResponse(
        shipment.id(),
        AddressDto.from(shipment.pickupAddress()),
        shipment.pickupArea(),
        AddressDto.from(shipment.dropoffAddress()),
        shipment.dropoffArea(),
        shipment.windowStart(),
        shipment.windowEnd(),
        shipment.notes(),
        shipment.status().name(),
        shipment.assignment().driverId(),
        shipment.assignment().vehicleId(),
        assignment,
        queue);
  }
}
