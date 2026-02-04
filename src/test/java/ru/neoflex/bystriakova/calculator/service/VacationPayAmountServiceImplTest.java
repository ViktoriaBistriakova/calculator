package ru.neoflex.bystriakova.calculator.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import ru.neoflex.bystriakova.calculator.dto.VacationPayResponse;
import ru.neoflex.bystriakova.calculator.integration.IsDayOffIntegrationService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VacationPayAmountServiceImplTest {

    @Mock
    private IsDayOffIntegrationService integrationService;

    @InjectMocks
    private VacationPayAmountServiceImpl service;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "personalIncomeTax", new BigDecimal("0.13"));
        ReflectionTestUtils.setField(service, "serviceResponseHoliday", '8');
    }

    @Test
    @DisplayName("Should calculate correct amount for standard salary and days")
    void shouldCalculateCorrectAmount_StandardCase() {
        BigDecimal salary = new BigDecimal("50000");
        int vacationDays = 14;

        VacationPayResponse result = service.calculateVacationPay(salary, vacationDays, null);

        assertNotNull(result);
        assertNotNull(result.getVacationPayAmount());
        assertEquals(0, result.getVacationPayAmount().compareTo(new BigDecimal("20784.93")));
    }

    @Test
    @DisplayName("Should calculate correct amount for one day vacation")
    void shouldCalculateCorrectAmount_OneDay() {
        BigDecimal salary = new BigDecimal("100000");
        int vacationDays = 1;

        VacationPayResponse result = service.calculateVacationPay(salary, vacationDays, null);

        assertEquals(0, result.getVacationPayAmount().compareTo(new BigDecimal("2969.28")));
    }

    @Test
    @DisplayName("Should calculate correct amount for maximum vacation days")
    void shouldCalculateCorrectAmount_MaxDays() {
        BigDecimal salary = new BigDecimal("30000");
        int vacationDays = 60;

        VacationPayResponse result = service.calculateVacationPay(salary, vacationDays, null);

        assertNotNull(result);
        assertNotNull(result.getVacationPayAmount());
        assertEquals(0, result.getVacationPayAmount().compareTo(new BigDecimal("53447.06")));
    }

    @Test
    @DisplayName("Should handle minimum salary correctly")
    void shouldHandleMinimumSalary() {
        BigDecimal salary = new BigDecimal("0.01");
        int vacationDays = 1;

        VacationPayResponse result = service.calculateVacationPay(salary, vacationDays, null);

        assertTrue(result.getVacationPayAmount().compareTo(BigDecimal.ZERO) >= 0);
    }


    @Test
    @DisplayName("Should exclude holidays from vacation days count")
    void shouldExcludeHolidays() {
        BigDecimal salary = new BigDecimal("50000");
        int vacationDays = 5;
        LocalDate startDate = LocalDate.of(2026, Month.JANUARY, 1);
        String markingDays = "88000";

        when(integrationService.checkIfDayIsHoliday(any(), any())).thenReturn(markingDays);

        VacationPayResponse result = service.calculateVacationPay(salary, vacationDays, startDate);

        assertNotNull(result);
        assertEquals(0, result.getVacationPayAmount().compareTo(new BigDecimal("4453.91")));
        verify(integrationService, times(1)).checkIfDayIsHoliday(startDate, vacationDays);
    }

    @Test
    @DisplayName("Should not exclude days when no holidays detected")
    void shouldNotExcludeDays_WhenNoHolidays() {
        BigDecimal salary = new BigDecimal("50000");
        int vacationDays = 3;
        LocalDate startDate = LocalDate.of(2026, Month.MARCH, 10);
        String markingDays = "000";

        when(integrationService.checkIfDayIsHoliday(any(), any())).thenReturn(markingDays);

        VacationPayResponse result = service.calculateVacationPay(salary, vacationDays, startDate);

        assertNotNull(result);
        assertEquals(0, result.getVacationPayAmount().compareTo(new BigDecimal("4453.91")));
        verify(integrationService, times(1)).checkIfDayIsHoliday(startDate, vacationDays);
    }

    @Test
    @DisplayName("Should handle all days as holidays (edge case)")
    void shouldHandleAllDaysAsHolidays() {
        BigDecimal salary = new BigDecimal("50000");
        int vacationDays = 3;
        LocalDate startDate = LocalDate.of(2026, Month.JANUARY, 1);
        String markingDays = "888";

        when(integrationService.checkIfDayIsHoliday(any(), any())).thenReturn(markingDays);

        VacationPayResponse result = service.calculateVacationPay(salary, vacationDays, startDate);

        assertEquals(0, result.getVacationPayAmount().compareTo(BigDecimal.ZERO));
        verify(integrationService, times(1)).checkIfDayIsHoliday(startDate, vacationDays);
    }

    @Test
    @DisplayName("Should handle zero salary correctly")
    void shouldHandleZeroSalary() {
        BigDecimal salary = BigDecimal.ZERO;
        int vacationDays = 5;

        VacationPayResponse result = service.calculateVacationPay(salary, vacationDays, null);

        assertEquals(0, result.getVacationPayAmount().compareTo(BigDecimal.ZERO));
    }

    @Test
    @DisplayName("Should handle very large salary without overflow")
    void shouldHandleLargeSalary() {
        BigDecimal salary = new BigDecimal("10000000");
        int vacationDays = 14;

        VacationPayResponse result = service.calculateVacationPay(salary, vacationDays, null);

        assertTrue(result.getVacationPayAmount().compareTo(BigDecimal.ZERO) > 0);
        assertNotEquals(BigDecimal.ZERO, result.getVacationPayAmount());
    }

    @Test
    @DisplayName("Should maintain precision with HALF_UP rounding")
    void shouldMaintainPrecision() {
        BigDecimal salary = new BigDecimal("10000.00");
        int vacationDays = 1;

        VacationPayResponse result = service.calculateVacationPay(salary, vacationDays, null);

        assertEquals(0, result.getVacationPayAmount().compareTo(new BigDecimal("296.93")));
    }
}