package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.validation.user.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class UserLoginDto {
    @Email
    private String email;

    @NotNull(message = "Password must not be null")
    @NotBlank(message = "Password must not be empty")
    @Size(min = 1, max = 255, message = "Password length must be between 1 and 255 characters")
    private String password;

    public UserLoginDto() {}

    public UserLoginDto(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    /**
     * Get the password of the user.
     *
     * @return Unhashed password of the user
     */
    public String getPassword() {
        return password;
    }

    @Override
    public String toString() {
        return "[email=%s, password=********]".formatted(email);
    }
}
