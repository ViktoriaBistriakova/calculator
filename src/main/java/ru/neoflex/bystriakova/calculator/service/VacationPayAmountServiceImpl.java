package ru.neoflex.bystriakova.calculator.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.neoflex.bystriakova.calculator.dto.VacationPayResponse;
import ru.neoflex.bystriakova.calculator.integration.IsDayOffIntegrationService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

import static java.math.RoundingMode.HALF_UP;

@Service
@RequiredArgsConstructor
@Slf4j
public class VacationPayAmountServiceImpl implements VacationPayAmountService {

    private static final BigDecimal AVERAGE_NUMBER_OF_DAYS_IN_MONTH = BigDecimal.valueOf(29.3);
    private final IsDayOffIntegrationService integrationService;
    @Value("${vacation.personal-income-tax}")
    private BigDecimal personalIncomeTax;
    @Value("${integration.isDayOff.service-response.holiday}")
    private char serviceResponseHoliday;

    @Override
    public VacationPayResponse calculateVacationPay(BigDecimal avgSalary, int vacationDays,
                                                    LocalDate vacationStartDate) {
        if (vacationStartDate == null) {
            return getVacationPayAmount(avgSalary, vacationDays);
        } else {
            return getVacationPayAmount(avgSalary, vacationDays, vacationStartDate);
        }
    }

    private VacationPayResponse getVacationPayAmount(BigDecimal avgSalary, int vacationDays) {
        log.info("getVacationPayAmount service method starts working \nInformation received: " +
                        "\nAverage salary for 12 months — {}, \nVacation days — {}",
                avgSalary, vacationDays);
        return calculatePay(avgSalary, vacationDays);
    }

    private VacationPayResponse getVacationPayAmount(BigDecimal avgSalary, int vacationDays,
                                                     LocalDate vacationStartDate) {
        log.info("getVacationPayAmount service method starts working \nInformation received: " +
                        "\nAverage salary for 12 months — {},\nVacation days — {},\nVacation start date — {}",
                avgSalary, vacationDays, vacationStartDate);
        String markingDaysList = integrationService.checkIfDayIsHoliday(vacationStartDate, vacationDays);
        long holidayCount = markingDaysList.chars().filter(c -> c == serviceResponseHoliday).count();
        vacationDays -= holidayCount;
        return calculatePay(avgSalary, vacationDays);
    }

    private VacationPayResponse calculatePay(BigDecimal avgSalary, int vacationDays) {
        BigDecimal averageDailyEarnings = avgSalary.divide(AVERAGE_NUMBER_OF_DAYS_IN_MONTH, 2, HALF_UP);
        BigDecimal amountOfVacationPayBeforeTaxes = averageDailyEarnings.multiply(BigDecimal.valueOf(vacationDays));
        BigDecimal amountToBePaid = amountOfVacationPayBeforeTaxes.multiply(
                BigDecimal.valueOf(1).subtract(personalIncomeTax)).setScale(2, RoundingMode.HALF_UP);
        return new VacationPayResponse(amountToBePaid);
    }
}