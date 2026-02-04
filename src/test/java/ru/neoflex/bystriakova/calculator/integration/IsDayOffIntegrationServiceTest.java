package ru.neoflex.bystriakova.calculator.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import ru.neoflex.bystriakova.calculator.exception.IsDayOffIntegrationServiceException;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

@ExtendWith(MockitoExtension.class)
class IsDayOffIntegrationServiceTest {
    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private IsDayOffIntegrationService integrationService;

    @BeforeEach
    void setUp() {
        setField(integrationService, "urlIsDayOffDefault", "https://isdayoff.ru/api/getdata");
        setField(integrationService, "urlIsDayOffArbitraryPeriodDateStart", "?date1=");
        setField(integrationService, "urlIsDayOffArbitraryPeriodDateEnd", "&date2=");
        setField(integrationService, "urlIsDayOffAddHolidays", "&delimeter=");
    }

    @Test
    void checkIfDayIsHoliday_Success() {
        LocalDate startDate = LocalDate.of(2024, 1, 10);
        Integer vacationDays = 14;
        String expectedResponse = "11100001110000";

        when(restTemplate.getForObject(anyString(), any())).thenReturn(expectedResponse);

        String result = integrationService.checkIfDayIsHoliday(startDate, vacationDays);

        assertEquals(expectedResponse, result);
        verify(restTemplate).getForObject(anyString(), any());
    }

    @Test
    void checkIfDayIsHoliday_RestClientException_ThrowsIntegrationException() {
        LocalDate startDate = LocalDate.of(2024, 1, 10);
        Integer vacationDays = 14;

        when(restTemplate.getForObject(anyString(), any()))
                .thenThrow(new RestClientException("Connection timeout"));

        IsDayOffIntegrationServiceException exception = assertThrows(
                IsDayOffIntegrationServiceException.class,
                () -> integrationService.checkIfDayIsHoliday(startDate, vacationDays)
        );

        assertEquals("IsDayOff API failed for date=2024-01-10, vacationDays=14",
                exception.getMessage());
        assertInstanceOf(RestClientException.class, exception.getCause());
        verify(restTemplate).getForObject(anyString(), any());
    }
}
