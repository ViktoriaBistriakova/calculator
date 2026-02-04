package ru.neoflex.bystriakova.calculator.service;

import ru.neoflex.bystriakova.calculator.dto.VacationPayResponse;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface VacationPayAmountService {

    VacationPayResponse calculateVacationPay(BigDecimal avgSalary, int vacationDays, LocalDate vacationStartDate);
}