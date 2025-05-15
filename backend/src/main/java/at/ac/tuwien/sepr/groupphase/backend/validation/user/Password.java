package at.ac.tuwien.sepr.groupphase.backend.validation.user;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = {})
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@NotNull(message = "Password must not be null")
@NotBlank(message = "Password must not be blank")
@Size(min = 8, max = 128, message = "Password must be between {min} and {max} characters")
@Pattern(regexp = "^[a-zA-Z0-9!@#$%^&*()_+\\-=\\[\\]{}|;:,.<>? \"']*$", message = "Password contains invalid characters")
@Pattern(regexp = "^(?=.*[A-Z]).*$", message = "Password must contain at least one uppercase character")
@Pattern(regexp = "^(?=.*[a-z]).*$", message = "Password must contain at least one lowercase character")
@Pattern(regexp = "^(?=.*[0-9]).*$", message = "Password must contain at least one number")
@Pattern(regexp = "^(?=.*[^a-zA-Z0-9]).*$", message = "Password must contain at least one special character")
public @interface Password {
    String message() default "Invalid password";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
