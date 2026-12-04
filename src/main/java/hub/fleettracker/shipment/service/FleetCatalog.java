package hub.fleettracker.shipment.service;

import hub.fleettracker.shipment.domain.Driver;
import hub.fleettracker.shipment.domain.Vehicle;
import hub.fleettracker.shipment.repository.InMemoryShipmentRepository;
import hub.fleettracker.shipment.security.DemoUsers;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class FleetCatalog {

  public List<Driver> drivers(boolean availableOnly) {
    List<Driver> drivers = List.of(
        new Driver(DemoUsers.DRIVER_AVERY, "Avery Chen", true),
        new Driver(DemoUsers.DRIVER_JORDAN, "Jordan Hale", true));
    if (!availableOnly) {
      return drivers;
    }
    return drivers.stream().filter(Driver::available).toList();
  }

  public List<Vehicle> vehicles(boolean availableOnly) {
    List<Vehicle> vehicles = List.of(
        new Vehicle(InMemoryShipmentRepository.VEHICLE_VAN_18, "Van 18", "van", true),
        new Vehicle(InMemoryShipmentRepository.VEHICLE_SPRINTER_4, "Sprinter 4", "sprinter", true));
    if (!availableOnly) {
      return vehicles;
    }
    return vehicles.stream().filter(Vehicle::available).toList();
  }

  public boolean isKnownVehicle(String vehicleId) {
    return vehicles(false).stream().anyMatch(vehicle -> vehicle.id().equals(vehicleId));
  }
}
