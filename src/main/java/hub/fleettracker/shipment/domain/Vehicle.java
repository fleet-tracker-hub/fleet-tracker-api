package hub.fleettracker.shipment.domain;

public record Vehicle(
    String id,
    String name,
    String kind,
    boolean available
) {
}
