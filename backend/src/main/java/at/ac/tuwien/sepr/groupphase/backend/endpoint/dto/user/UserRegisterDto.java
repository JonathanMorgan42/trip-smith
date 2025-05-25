package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user;


import at.ac.tuwien.sepr.groupphase.backend.validation.user.Email;
import at.ac.tuwien.sepr.groupphase.backend.validation.user.Name;
import at.ac.tuwien.sepr.groupphase.backend.validation.user.Password;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserRegisterDto {
    @Name
    private String name;

    @Email
    private String email;

    @Password
    private String password;

    @Override
    public String toString() {
        return "[name=%s, email=%s, password=********]".formatted(name, email);
    }
}
