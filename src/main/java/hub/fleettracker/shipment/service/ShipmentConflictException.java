package hub.fleettracker.shipment.service;

public final class ShipmentConflictException extends RuntimeException {

  private final String shipmentId;
  private final String reasonCode;

  public ShipmentConflictException(String shipmentId, String reasonCode, String detail) {
    super(detail);
    this.shipmentId = shipmentId;
    this.reasonCode = reasonCode;
  }

  public String getShipmentId() {
    return shipmentId;
  }

  public String getReasonCode() {
    return reasonCode;
  }
}
