package at.ac.tuwien.sepr.groupphase.backend.validation.trip;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.BeanWrapperImpl;

import java.time.LocalDate;

public class ValidDateRangeValidator implements ConstraintValidator<ValidDateRange, Object> {
    private String startDateField;
    private String endDateField;

    @Override
    public void initialize(ValidDateRange constraintAnnotation) {
        this.startDateField = constraintAnnotation.startDate();
        this.endDateField = constraintAnnotation.endDate();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        BeanWrapperImpl bean = new BeanWrapperImpl(value);
        LocalDate startDate = (LocalDate) bean.getPropertyValue(startDateField);
        LocalDate endDate = (LocalDate) bean.getPropertyValue(endDateField);

        if (startDate == null || endDate == null) {
            return true; // Let @NotNull handle null validation
        }

        return !endDate.isBefore(startDate);
    }

}
