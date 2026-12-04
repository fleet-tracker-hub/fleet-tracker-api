package hub.fleettracker.shipment.web.dto;

import java.util.List;
import java.util.UUID;

/** Assign returns the full shipment body plus a driver queue snippet. */
public record AssignShipmentResponse(
    String id,
    AddressDto pickupAddress,
    String pickupArea,
    AddressDto dropoffAddress,
    String dropoffArea,
    String windowStart,
    String windowEnd,
    String notes,
    String status,
    UUID assignedDriverId,
    String assignedVehicleId,
    AssignmentResponse assignment,
    DriverQueueSnippet queue
) {
  public record DriverQueueSnippet(
      UUID driverId,
      int position,
      List<QueueItemResponse> items
  ) {
  }
}
