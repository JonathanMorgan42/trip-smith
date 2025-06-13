package at.ac.tuwien.sepr.groupphase.backend.validation.transportation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = ValidDateTimeRangeValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ValidDateTimeRange {
    String message() default "End date time must be after start date time";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    String startDateTime();

    String endDateTime();
}