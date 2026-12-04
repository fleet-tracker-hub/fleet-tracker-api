package hub.fleettracker.shipment.domain;

import java.util.Objects;
import java.util.UUID;

public final class Shipment {

  private final String id;
  private final Address pickupAddress;
  private final String pickupArea;
  private final Address dropoffAddress;
  private final String dropoffArea;
  private final String windowStart;
  private final String windowEnd;
  private String notes;
  private ShipmentStatus status;
  private Assignment assignment;

  public Shipment(
      String id,
      Address pickupAddress,
      String pickupArea,
      Address dropoffAddress,
      String dropoffArea,
      String windowStart,
      String windowEnd,
      String notes,
      ShipmentStatus status
  ) {
    this.id = Objects.requireNonNull(id);
    this.pickupAddress = Objects.requireNonNull(pickupAddress);
    this.pickupArea = Objects.requireNonNull(pickupArea);
    this.dropoffAddress = Objects.requireNonNull(dropoffAddress);
    this.dropoffArea = Objects.requireNonNull(dropoffArea);
    this.windowStart = Objects.requireNonNull(windowStart);
    this.windowEnd = Objects.requireNonNull(windowEnd);
    this.notes = notes;
    this.status = Objects.requireNonNull(status);
  }

  public String id() {
    return id;
  }

  public Address pickupAddress() {
    return pickupAddress;
  }

  public String pickupArea() {
    return pickupArea;
  }

  public Address dropoffAddress() {
    return dropoffAddress;
  }

  public String dropoffArea() {
    return dropoffArea;
  }

  public String windowStart() {
    return windowStart;
  }

  public String windowEnd() {
    return windowEnd;
  }

  public String notes() {
    return notes;
  }

  public ShipmentStatus status() {
    return status;
  }

  public Assignment assignment() {
    return assignment;
  }

  public void assign(Assignment assignment, String notes) {
    this.assignment = Objects.requireNonNull(assignment);
    this.status = ShipmentStatus.assigned;
    if (notes != null && !notes.isBlank()) {
      this.notes = notes;
    }
  }

  public void markEnRoute() {
    this.status = ShipmentStatus.en_route;
  }

  public boolean isAssignedTo(UUID driverId) {
    return assignment != null && assignment.driverId().equals(driverId);
  }
}
