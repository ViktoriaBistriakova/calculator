package ru.neoflex.bystriakova.calculator.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import ru.neoflex.bystriakova.calculator.dto.VacationPayResponse;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class VacationPayAmountServiceImplTest {

    @InjectMocks
    private VacationPayAmountServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new VacationPayAmountServiceImpl();
        ReflectionTestUtils.setField(service, "personalIncomeTax",
                new BigDecimal("0.13"));
    }

    @Test
    void standardCase() {
        BigDecimal salary = new BigDecimal("50000");
        int vacationDays = 14;

        VacationPayResponse result = service.getVacationPayAmount(salary, vacationDays);

        assertNotNull(result);
        assertNotNull(result.getVacationPayAmount());
        assertEquals(new BigDecimal("20784.93"), result.getVacationPayAmount());
    }

    @Test
    void oneDay() {
        BigDecimal salary = new BigDecimal("100000");
        int vacationDays = 1;

        VacationPayResponse result = service.getVacationPayAmount(salary, vacationDays);

        assertNotNull(result);
        assertEquals(new BigDecimal("2969.28"), result.getVacationPayAmount());
    }

    @Test
    void maximumDays() {
        BigDecimal salary = new BigDecimal("30000");
        int vacationDays = 60;

        VacationPayResponse result = service.getVacationPayAmount(salary, vacationDays);

        assertNotNull(result);
        assertTrue(result.getVacationPayAmount().compareTo(BigDecimal.ZERO) > 0);
    }
}
