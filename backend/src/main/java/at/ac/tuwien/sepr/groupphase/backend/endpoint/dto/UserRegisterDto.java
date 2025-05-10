package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;


import at.ac.tuwien.sepr.groupphase.backend.validation.Email;
import at.ac.tuwien.sepr.groupphase.backend.validation.Password;
import at.ac.tuwien.sepr.groupphase.backend.validation.Name;

public record UserRegisterDto(
    @Name String name,
    @Email String email,
    @Password String password
) {
}
