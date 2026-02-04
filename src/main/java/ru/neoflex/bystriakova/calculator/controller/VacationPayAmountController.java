package ru.neoflex.bystriakova.calculator.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.neoflex.bystriakova.calculator.dto.VacationPayResponse;
import ru.neoflex.bystriakova.calculator.service.VacationPayAmountService;
import ru.neoflex.bystriakova.calculator.validator.ValidDateRange;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/vacation")
@RequiredArgsConstructor
@Validated
@Slf4j
public class VacationPayAmountController {

    private final VacationPayAmountService service;

    @GetMapping("/calculate")
    public ResponseEntity<VacationPayResponse> getInfo(@RequestParam
                                                       @NotNull(message = "Salary is mandatory")
                                                       @DecimalMin(value = "0.01", message = "Salary must be positive")
                                                       BigDecimal avgSalary,
                                                       @RequestParam
                                                       @NotNull(message = "Number of vacation days is mandatory")
                                                       @Min(value = 1, message = "Minimum 1 day of vacation")
                                                       @Max(value = 60, message = "Maximum 60 days of vacation")
                                                       Integer vacationDays,
                                                       @RequestParam(required = false)
                                                       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                                                       @ValidDateRange
                                                       LocalDate vacationStartDate) {
        VacationPayResponse response = service.calculateVacationPay(avgSalary, vacationDays, vacationStartDate);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}