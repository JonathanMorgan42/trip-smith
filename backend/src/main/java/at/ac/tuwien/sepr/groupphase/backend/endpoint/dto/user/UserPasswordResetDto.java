package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user;

public record UserPasswordResetDto(
    String token,
    String password
){
}
