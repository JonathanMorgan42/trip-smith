package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;


import at.ac.tuwien.sepr.groupphase.backend.validation.user.Email;
import at.ac.tuwien.sepr.groupphase.backend.validation.user.Name;
import at.ac.tuwien.sepr.groupphase.backend.validation.user.Password;

public class UserRegisterDto {
    @Name
    private String name;

    @Email
    private String email;

    @Password
    private String password;

    public UserRegisterDto() {}

    public UserRegisterDto(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    /**
     * Get the password of the registration request.
     *
     * @return Unhashed password
     */
    public String getPassword() {
        return password;
    }

    @Override
    public String toString() {
        return "[name=%s, email=%s, password=********]".formatted(name, email);
    }
}
