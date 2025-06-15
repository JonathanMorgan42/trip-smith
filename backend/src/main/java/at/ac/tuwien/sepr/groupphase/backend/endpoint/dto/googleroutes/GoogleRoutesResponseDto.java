package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.googleroutes;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record GoogleRoutesResponseDto(
    @JsonProperty("routes") List<Route> routes
) {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Route(
        @JsonProperty("distanceMeters") Integer distanceMeters,
        @JsonProperty("duration") String duration,
        @JsonProperty("polyline") Polyline polyline,
        @JsonProperty("travelAdvisory") FuelConsumption fuelConsumption
    ) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Polyline(
        @JsonProperty("encodedPolyline") String encodedPolyline
    ) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record FuelConsumption(
        @JsonProperty("fuelConsumptionMicroliters") Long fuelConsumptionMicroliters
    ) {
    }
}