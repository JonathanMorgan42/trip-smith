package at.ac.tuwien.sepr.groupphase.backend.utils;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripDetailDto;

import java.time.LocalDate;

public class TripBuilders {
    public static TripDetailDto.TripDetailDtoBuilder defaultTripDetailDto() {
        return TripDetailDto.builder().id(-1L).name("My amazing Trip").startDate(LocalDate.now()).endDate(LocalDate.now().plusDays(10)).ownerName("coolOwner");
    }
}
