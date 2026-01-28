package ru.neoflex.bystriakova.calculator.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.neoflex.bystriakova.calculator.dto.VacationPayResponse;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static java.math.RoundingMode.HALF_UP;

@Service
@RequiredArgsConstructor
@Slf4j
public class VacationPayAmountServiceImpl implements VacationPayAmountService {

    public static final BigDecimal AVERAGE_NUMBER_OF_DAYS_IN_MONTH = BigDecimal.valueOf(29.3);

    @Value("${vacation.personal-income-tax}")
    private BigDecimal personalIncomeTax;

    @Override
    public VacationPayResponse getVacationPayAmount(BigDecimal avgSalary, Integer vacationDays) {
        log.info("getVacationPayAmount service method starts working \nInformation received: " +
                        "\nAverage salary for 12 months — {}, \n Vacation days — {}",
                avgSalary, vacationDays);
        VacationPayResponse response = new VacationPayResponse();

        BigDecimal averageDailyEarnings = avgSalary.divide(AVERAGE_NUMBER_OF_DAYS_IN_MONTH, 2, HALF_UP);
        BigDecimal amountOfVacationPayBeforeTaxes = averageDailyEarnings.multiply(BigDecimal.valueOf(vacationDays));
        BigDecimal amountToBePaid = amountOfVacationPayBeforeTaxes.multiply(
                BigDecimal.valueOf(1).subtract(personalIncomeTax)).setScale(2, RoundingMode.HALF_UP);

        response.setVacationPayAmount(amountToBePaid);
        log.info("getVacationPayAmount service method ends. Calculation result — {}", response);
        return response;
    }
}