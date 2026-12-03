package hub.fleettracker.shipment.domain;

public record Address(
    String line1,
    String city,
    String state,
    String postalCode
) {
}
