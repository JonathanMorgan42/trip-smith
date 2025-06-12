package at.ac.tuwien.sepr.groupphase.backend.utils;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripDetailDto;

import java.time.LocalDate;

import static at.ac.tuwien.sepr.groupphase.backend.utils.UserBuilder.defaultUserInfoDtoBuilder;

public class TripBuilders {
    public static TripDetailDto.TripDetailDtoBuilder defaultTripDetailDto() {
        return TripDetailDto.builder().id(-1L).name("My amazing Trip").startDate(LocalDate.now()).endDate(LocalDate.now().plusDays(10)).owner(defaultUserInfoDtoBuilder().build());
    }
}
