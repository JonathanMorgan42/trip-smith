package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user;

import at.ac.tuwien.sepr.groupphase.backend.validation.user.Password;

public record UserPasswordResetDto(
    // TODO: add validation?
    String token,
    @Password
    String password
){
}
