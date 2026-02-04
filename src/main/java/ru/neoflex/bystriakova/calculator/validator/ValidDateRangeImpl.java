package ru.neoflex.bystriakova.calculator.validator;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.time.LocalDate;
import java.time.Year;

public class ValidDateRangeImpl implements ConstraintValidator<ValidDateRange, LocalDate> {
    private LocalDate minDate;
    private LocalDate maxDate;

    @Override
    public void initialize(ValidDateRange constraintAnnotation) {
        this.minDate = LocalDate.now();
        this.maxDate = Year.now().plusYears(1)
                .atMonth(java.time.Month.DECEMBER)
                .atEndOfMonth();
    }

    @Override
    public boolean isValid(LocalDate value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return !value.isBefore(minDate) && !value.isAfter(maxDate);
    }
}