package at.ac.tuwien.sepr.groupphase.backend.repository.dto;

public record ApplicationUserRegisterDto(
    String username,
    String email,
    String password
) {
}
