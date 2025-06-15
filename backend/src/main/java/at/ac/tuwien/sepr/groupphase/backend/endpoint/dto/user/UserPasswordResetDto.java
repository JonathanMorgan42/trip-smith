package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user;

import at.ac.tuwien.sepr.groupphase.backend.validation.user.Password;
import jakarta.validation.constraints.NotBlank;

public record UserPasswordResetDto(
    @NotBlank
    String token,
    @Password
    String password
) {
}
