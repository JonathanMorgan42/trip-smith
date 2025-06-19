package at.ac.tuwien.sepr.groupphase.backend.utils;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
import at.ac.tuwien.sepr.groupphase.backend.entity.Note;

import java.time.LocalDate;

public class LocationBuilders {
    public static LocationCreateDto.LocationCreateDtoBuilder defaultLocationCreateDto() {
        return LocationCreateDto.builder().locationName("Constantinople").startDate(LocalDate.of(1453, 4, 6)).endDate(LocalDate.of(1453, 5, 29))
            .longitude(41.03)
            .latitude(28.935).type(
                LocationType.CITY);
    }

    public static LocationUpdateDto.LocationUpdateDtoBuilder defaultLocationUpdateDto() {
        return LocationUpdateDto.builder().locationName("Constantinople").startDate(LocalDate.of(1453, 4, 6)).endDate(LocalDate.of(1453, 5, 29))
            .longitude(41.03)
            .latitude(28.935).type(
                LocationType.CITY);
    }

    public static Location.LocationBuilder defaultLocation() {
        return Location.builder().id(42L).locationName("Constantinople").startDate(LocalDate.of(1453, 4, 6)).endDate(LocalDate.of(1453, 5, 29))
            .longitude(41.03)
            .latitude(28.935)
            .type(LocationType.CITY)
            .note(new Note(42L, "A side gate is still open, we can enter this way!"))
            .trip(TripBuilders.defaultTrip().build());
    }

    public static LocationDto.LocationDtoBuilder defaultLocationDto() {
        return LocationDto.builder().id(42L).locationName("Constantinople").startDate(LocalDate.of(1453, 4, 6)).endDate(LocalDate.of(1453, 5, 29))
            .longitude(41.03)
            .latitude(28.935).type(
                LocationType.CITY)
            .tripId(TripBuilders.defaultTrip().build().getId());
    }
}
