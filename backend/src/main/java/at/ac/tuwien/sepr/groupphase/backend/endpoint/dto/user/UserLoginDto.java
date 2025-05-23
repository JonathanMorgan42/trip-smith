package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user;

import at.ac.tuwien.sepr.groupphase.backend.validation.user.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserLoginDto {
    @Email
    private String email;

    @NotNull(message = "Password must not be null")
    @NotBlank(message = "Password must not be empty")
    @Size(min = 1, max = 255, message = "Password length must be between 1 and 255 characters")
    private String password;

    @Override
    public String toString() {
        return "[email=%s, password=********]".formatted(email);
    }
}
