package ru.neoflex.bystriakova.calculator.service;

import ru.neoflex.bystriakova.calculator.dto.VacationPayResponse;

import java.math.BigDecimal;

public interface VacationPayAmountService {
    VacationPayResponse getVacationPayAmount(BigDecimal avgSalary, Integer vacationDays);
}