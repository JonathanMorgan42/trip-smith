package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user;

import lombok.Builder;

@Builder
public record UserInfoDto(
    Long id,
    String name,
    String email
) {
}
