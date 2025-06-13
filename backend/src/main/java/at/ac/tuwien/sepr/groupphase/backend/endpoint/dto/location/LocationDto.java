package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location;

import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.LocalDate;

/**
 * A dto representing a location, where the relationship infos are omitted.
 *
 * @param id               id the id of the location
 * @param tripId           the id of the corresponding tip
 * @param latitude         the latitude
 * @param longitude        the longitude
 * @param country          the country
 * @param city             the city or null
 * @param postalCode       the postal code or null
 * @param formattedAddress the address or null
 * @param locationName     the name of the location or null
 * @param startDate        the start date
 * @param endDate          the end date
 * @param type             the type of location (COUNTRY, CITY, ADDRESS)
 */
@Builder
public record LocationDto(
    Long id,
    @NotNull
    Long tripId,
    @NotNull
    Double latitude,
    @NotNull
    Double longitude,
    String country,
    String city,
    String postalCode,
    String formattedAddress,
    String locationName,
    LocalDate startDate,
    LocalDate endDate,
    @NotNull
    LocationType type
) {
}
