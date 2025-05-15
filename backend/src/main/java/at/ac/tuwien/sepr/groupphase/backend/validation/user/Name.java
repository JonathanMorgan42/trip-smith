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
@NotNull(message = "Name must not be null")
@NotBlank(message = "Name must not be blank")
@Size(min = 2, max = 32, message = "Name must be between {min} and {max} characters")
@Pattern(regexp = "[A-Za-zÀ-ÖØ-öø-ÿ]+((\\. |[ '.-])[A-Za-zÀ-ÖØ-öø-ÿ]+)*", message = "Invalid name")
public @interface Name {
    String message() default "Invalid name";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
