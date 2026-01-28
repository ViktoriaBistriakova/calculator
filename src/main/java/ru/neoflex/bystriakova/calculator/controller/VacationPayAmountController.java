package ru.neoflex.bystriakova.calculator.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.neoflex.bystriakova.calculator.dto.VacationPayResponse;
import ru.neoflex.bystriakova.calculator.service.VacationPayAmountService;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/vacation")
@RequiredArgsConstructor
@Validated
public class VacationPayAmountController {

    private final VacationPayAmountService service;

    @GetMapping("/calculate")
    public ResponseEntity<VacationPayResponse> getVacationPayAmount(@RequestParam
                                                                    @NotNull(message = "Salary is required")
                                                                    @DecimalMin(value = "0.01", message = "Salary must be positive")
                                                                    BigDecimal avgSalary,
                                                                    @RequestParam
                                                                    @NotNull(message = "Number of vacation days is required")
                                                                    @Min(value = 1, message = "Minimum 1 day of vacation")
                                                                    @Max(value = 60, message = "Maximum 60 days of vacation")
                                                                    Integer vacationDays) {
        VacationPayResponse response = service.getVacationPayAmount(avgSalary, vacationDays);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}