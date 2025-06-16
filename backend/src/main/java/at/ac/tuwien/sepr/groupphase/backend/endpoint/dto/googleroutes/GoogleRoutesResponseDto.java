package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.googleroutes;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

import java.util.List;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record GoogleRoutesResponseDto(
    @JsonProperty("routes") List<Route> routes
) {

    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Route(
        @JsonProperty("distanceMeters") Integer distanceMeters,
        @JsonProperty("duration") String duration,
        @JsonProperty("polyline") Polyline polyline,
        @JsonProperty("travelAdvisory") FuelConsumption fuelConsumption
    ) {
    }

    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Polyline(
        @JsonProperty("encodedPolyline") String encodedPolyline
    ) {
    }

    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record FuelConsumption(
        @JsonProperty("fuelConsumptionMicroliters") Long fuelConsumptionMicroliters
    ) {
    }
}