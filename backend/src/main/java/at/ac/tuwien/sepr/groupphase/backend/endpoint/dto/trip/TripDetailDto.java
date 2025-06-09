package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserInfoDto;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record TripDetailDto(
    Long id,
    String name,
    LocalDate startDate,
    LocalDate endDate,
    UserInfoDto owner,
    Boolean isOwner
) {
}