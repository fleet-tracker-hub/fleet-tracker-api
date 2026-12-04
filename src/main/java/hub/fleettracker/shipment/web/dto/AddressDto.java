package hub.fleettracker.shipment.web.dto;

import hub.fleettracker.shipment.domain.Address;

public record AddressDto(
    String line1,
    String city,
    String state,
    String postalCode
) {
  public static AddressDto from(Address address) {
    return new AddressDto(address.line1(), address.city(), address.state(), address.postalCode());
  }
}
