package hub.fleettracker.shipment.config;

import hub.fleettracker.shipment.generated.openapi.model.ShipmentStatus;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.format.FormatterRegistry;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * OpenAPI enums use JsonValue strings (unassigned). Spring MVC request-param binding
 * defaults to Enum.valueOf (UNASSIGNED) — map via fromValue instead.
 */
@Configuration
public class OpenApiWebConfig implements WebMvcConfigurer {

  @Override
  public void addFormatters(@NonNull FormatterRegistry registry) {
    registry.addConverter(new Converter<String, ShipmentStatus>() {
      @Override
      public ShipmentStatus convert(@NonNull String source) {
        return ShipmentStatus.fromValue(source);
      }
    });
  }
}
