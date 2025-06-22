package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation;

import at.ac.tuwien.sepr.groupphase.backend.entity.GasType;
import at.ac.tuwien.sepr.groupphase.backend.entity.TransportationMode;
import at.ac.tuwien.sepr.groupphase.backend.validation.transportation.ValidDateTimeRange;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
@ValidDateTimeRange(startDateTime = "departureTime", endDateTime = "arrivalTime", message = "Start date must be before end date")
public record TransportationCreateDto(
    @NotNull(message = "City Id is required")
    Long cityId,

    @NotNull(message = "Transport mode is required")
    TransportationMode transportationMode,

    @NotNull(message = "Start address is required")
    @Size(min = 1, max = 500, message = "Start address must be between 1 and 500 characters")
    String startAddress,

    @NotNull(message = "End address is required")
    @Size(min = 1, max = 500, message = "End address must be between 1 and 500 characters")
    String endAddress,

    @PositiveOrZero(message = "Estimated cost cannot be negative")
    @DecimalMax(value = "999999.99", message = "Estimated cost cannot exceed 999,999.99")
    BigDecimal estimatedCost,

    @PositiveOrZero(message = "Fuel price cannot be negative")
    @DecimalMax(value = "99.999", message = "Fuel price cannot exceed 99.999")
    BigDecimal fuelPrice,

    GasType gasType,
    LocalDateTime departureTime,
    LocalDateTime arrivalTime,
    Boolean avoidTolls,
    Boolean avoidHighways,
    Boolean avoidFerries
) {
}
