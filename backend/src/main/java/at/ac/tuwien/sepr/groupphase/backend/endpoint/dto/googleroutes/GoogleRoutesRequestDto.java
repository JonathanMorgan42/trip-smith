package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.googleroutes;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record GoogleRoutesRequestDto(
    @JsonProperty("origin") Origin origin,
    @JsonProperty("destination") Destination destination,
    @JsonProperty("travelMode") String travelMode,
    @JsonProperty("routingPreference") String routingPreference,
    @JsonProperty("computeAlternativeRoutes") boolean computeAlternativeRoutes,
    @JsonProperty("routeModifiers") RouteModifiers routeModifiers,
    @JsonProperty("languageCode") String languageCode,
    @JsonProperty("units") String units,
    @JsonProperty("extraComputations") List<String> extraComputations
) {

    public record Origin(@JsonProperty("address") String address) {}

    public record Destination(@JsonProperty("address") String address) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record RouteModifiers(
        @JsonProperty("avoidTolls") Boolean avoidTolls,
        @JsonProperty("avoidHighways") Boolean avoidHighways,
        @JsonProperty("avoidFerries") Boolean avoidFerries,
        @JsonProperty("vehicleInfo") VehicleInfo vehicleInfo
    ) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record VehicleInfo(
        @JsonProperty("emissionType") String emissionType
    ) {}
}