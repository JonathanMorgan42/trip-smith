package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation;

import at.ac.tuwien.sepr.groupphase.backend.entity.GasType;
import at.ac.tuwien.sepr.groupphase.backend.entity.TransportationMode;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
public record TransportationDto(
    Long id,
    Long tripId,
    Long cityId,
    TransportationMode transportationMode,
    String encodedPolyline,
    Integer distanceMeters,
    Integer durationSeconds,
    String startAddress,
    String endAddress,
    BigDecimal estimatedCost,
    BigDecimal fuelPrice,
    GasType gasType,
    LocalDateTime departureTime,
    LocalDateTime arrivalTime,
    Boolean avoidTolls,
    Boolean avoidHighways,
    Boolean avoidFerries
) {

}