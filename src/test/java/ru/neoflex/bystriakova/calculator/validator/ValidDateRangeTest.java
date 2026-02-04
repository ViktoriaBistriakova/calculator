package ru.neoflex.bystriakova.calculator.validator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.Year;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidDateRangeTest {
    private final ValidDateRangeImpl validator = new ValidDateRangeImpl();

    @BeforeEach
    void setUp() {
        validator.initialize(null);
    }

    @Test
    void shouldAcceptToday() {
        LocalDate today = LocalDate.now();
        assertTrue(validator.isValid(today, null));
    }

    @Test
    void shouldAcceptTomorrow() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        assertTrue(validator.isValid(tomorrow, null));
    }

    @Test
    void shouldAcceptEndOfNextYear() {
        LocalDate endOfNextYear = Year.now().plusYears(1)
                .atMonth(java.time.Month.DECEMBER)
                .atEndOfMonth();
        assertTrue(validator.isValid(endOfNextYear, null));
    }

    @Test
    void shouldRejectYesterday() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        assertFalse(validator.isValid(yesterday, null));
    }

    @Test
    void shouldRejectStartOfYearAfterNext() {
        LocalDate startOfYearAfterNext = Year.now().plusYears(2).atDay(1);
        assertFalse(validator.isValid(startOfYearAfterNext, null));
    }

    @Test
    void shouldAcceptNull() {
        assertTrue(validator.isValid(null, null));
    }
}
