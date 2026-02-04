package ru.neoflex.bystriakova.calculator.validator;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidDateRangeImpl.class)
public @interface ValidDateRange {
    String message() default "Date must be between today and the end of next year";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
