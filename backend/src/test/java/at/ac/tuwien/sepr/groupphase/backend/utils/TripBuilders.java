package at.ac.tuwien.sepr.groupphase.backend.utils;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Note;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;

import java.time.LocalDate;

import static at.ac.tuwien.sepr.groupphase.backend.utils.UserBuilder.defaultUserInfoDtoBuilder;

public class TripBuilders {
    public static TripDetailDto.TripDetailDtoBuilder defaultTripDetailDto() {
        return TripDetailDto.builder().id(42L).name("Ottoman Field Trip").startDate(LocalDate.of(1452, 10, 10)).endDate(LocalDate.of(1453, 5, 29))
            .owner(defaultUserInfoDtoBuilder().build());
    }

    public static TripUpdateDto.TripUpdateDtoBuilder defaultTripUpdateDto() {
        return TripUpdateDto.builder().id(42L).name("Ottoman Field Trip").startDate(LocalDate.of(1452, 10, 10)).endDate(LocalDate.of(1453, 5, 29));
    }

    public static Trip.TripBuilder defaultTrip() {
        return Trip.builder().id(42L).name("Ottoman Field Trip").startDate(LocalDate.of(1452, 10, 10)).endDate(LocalDate.of(1453, 5, 29))
            .note(new Note(42L, "With those new cannons it should be a walk in the park"));
    }
}
