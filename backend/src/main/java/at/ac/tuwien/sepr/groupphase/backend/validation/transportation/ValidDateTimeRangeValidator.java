package at.ac.tuwien.sepr.groupphase.backend.validation.transportation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.BeanWrapperImpl;

import java.time.LocalDateTime;

public class ValidDateTimeRangeValidator implements ConstraintValidator<ValidDateTimeRange, Object> {
    private String startDateTimeField;
    private String endDateTimeField;

    @Override
    public void initialize(ValidDateTimeRange constraintAnnotation) {
        this.startDateTimeField = constraintAnnotation.startDateTime();
        this.endDateTimeField = constraintAnnotation.endDateTime();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        BeanWrapperImpl bean = new BeanWrapperImpl(value);
        LocalDateTime startDateTime = (LocalDateTime) bean.getPropertyValue(startDateTimeField);
        LocalDateTime endDateTime = (LocalDateTime) bean.getPropertyValue(endDateTimeField);

        if (startDateTime == null || endDateTime == null) {
            return true; // Let @NotNull handle null validation
        }

        return !endDateTime.isBefore(startDateTime);
    }
}
