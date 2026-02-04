package ru.neoflex.bystriakova.calculator.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class VacationPayResponse {
    BigDecimal vacationPayAmount;
}