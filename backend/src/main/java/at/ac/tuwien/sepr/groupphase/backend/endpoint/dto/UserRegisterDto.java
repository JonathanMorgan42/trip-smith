package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;


import at.ac.tuwien.sepr.groupphase.backend.validation.Email;
import at.ac.tuwien.sepr.groupphase.backend.validation.Password;
import at.ac.tuwien.sepr.groupphase.backend.validation.Username;

public record UserRegisterDto(
    @Username String username,
    @Email String email,
    @Password String password
) {
}
