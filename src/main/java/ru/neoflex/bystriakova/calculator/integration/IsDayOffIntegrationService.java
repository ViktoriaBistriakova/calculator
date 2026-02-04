package ru.neoflex.bystriakova.calculator.integration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import ru.neoflex.bystriakova.calculator.exception.IsDayOffIntegrationServiceException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class IsDayOffIntegrationService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    private final RestTemplate restTemplate;
    @Value("${integration.isDayOff.url.default}")
    private String urlIsDayOffDefault;
    @Value("${integration.isDayOff.url.obtaining-data-for-arbitrary-period.date-start}")
    private String urlIsDayOffArbitraryPeriodDateStart;
    @Value("${integration.isDayOff.url.obtaining-data-for-arbitrary-period.date-end}")
    private String urlIsDayOffArbitraryPeriodDateEnd;
    @Value("${integration.isDayOff.url.add-holidays}")
    private String urlIsDayOffAddHolidays;

    public String checkIfDayIsHoliday(LocalDate localDate, Integer vacationDays) {
        try {
            String urlMarkingDaysList = urlIsDayOffDefault + urlIsDayOffArbitraryPeriodDateStart
                    + localDate.format(DATE_FORMATTER) + urlIsDayOffArbitraryPeriodDateEnd +
                    localDate.plusDays(vacationDays).format(DATE_FORMATTER) + urlIsDayOffAddHolidays;
            return restTemplate.getForObject(urlMarkingDaysList, String.class);
        } catch (RestClientException e) {
            log.error("Failed to check holidays via IsDayOff API for date={}, vacationDays={}. Error: {}",
                    localDate, vacationDays, e.getMessage());
            throw new IsDayOffIntegrationServiceException(
                    String.format("IsDayOff API failed for date=%s, vacationDays=%d", localDate, vacationDays), e);
        }
    }
}