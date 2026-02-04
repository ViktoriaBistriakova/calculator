package ru.neoflex.bystriakova.calculator.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.neoflex.bystriakova.calculator.dto.VacationPayResponse;
import ru.neoflex.bystriakova.calculator.service.VacationPayAmountServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VacationPayAmountController.class)
class VacationPayAmountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private VacationPayAmountServiceImpl service;

    @Test
    void calculateVacationPay_ValidParameters_ReturnsOk() throws Exception {
        mockMvc.perform(get("/api/vacation/calculate")
                        .param("avgSalary", "10000")
                        .param("vacationDays", "14"))
                .andExpect(status().isOk());
    }

    @Test
    void calculateVacationPay_MissingSalary_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/vacation/calculate")
                        .param("vacationDays", "14"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void calculateVacationPay_MissingVacationDays_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/vacation/calculate")
                        .param("avgSalary", "50000"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void calculateVacationPay_NegativeSalary_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/vacation/calculate")
                        .param("avgSalary", "-1000")
                        .param("vacationDays", "14"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.message").value("Salary must be positive"));
    }

    @Test
    void calculateVacationPay_ZeroSalary_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/vacation/calculate")
                        .param("avgSalary", "0")
                        .param("vacationDays", "14"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Salary must be positive"));
    }

    @Test
    void calculateVacationPay_TooFewVacationDays_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/vacation/calculate")
                        .param("avgSalary", "50000")
                        .param("vacationDays", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Minimum 1 day of vacation"));
    }

    @Test
    void calculateVacationPay_TooManyVacationDays_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/vacation/calculate")
                        .param("avgSalary", "50000")
                        .param("vacationDays", "61"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Maximum 60 days of vacation"));
    }

    @Test
    void calculateVacationPay_InvalidSalaryType_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/vacation/calculate")
                        .param("avgSalary", "not_a_number")
                        .param("vacationDays", "14"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid Parameter Type"))
                .andExpect(jsonPath("$.message").
                        value("Parameter 'avgSalary' should be of type BigDecimal"));
    }

    @Test
    void calculateVacationPay_InvalidDaysType_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/vacation/calculate")
                        .param("avgSalary", "50000")
                        .param("vacationDays", "not_a_number"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid Parameter Type"))
                .andExpect(jsonPath("$.message").
                        value("Parameter 'vacationDays' should be of type Integer"));
    }

    @Test
    void calculateVacationPay_ServiceThrowsException_ReturnsBadRequest() throws Exception {
        when(service.calculateVacationPay(any(BigDecimal.class), any(Integer.class), isNull()))
                .thenThrow(new IllegalArgumentException("Invalid calculation"));

        mockMvc.perform(get("/api/vacation/calculate")
                        .param("avgSalary", "50000")
                        .param("vacationDays", "14"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid Argument"))
                .andExpect(jsonPath("$.message").value("Invalid calculation"));
    }

    @Test
    void calculateVacationPay_WithStartDate_DateIsOptional_ReturnsOk() throws Exception {
        VacationPayResponse expectedResponse = new VacationPayResponse(new BigDecimal("20784.93"));

        when(service.calculateVacationPay(
                any(BigDecimal.class),
                any(Integer.class),
                isNull()))
                .thenReturn(expectedResponse);

        mockMvc.perform(get("/api/vacation/calculate")
                        .param("avgSalary", "50000")
                        .param("vacationDays", "14"))
                .andExpect(status().isOk());
    }

    @Test
    void calculateVacationPay_WithStartDate_InvalidDateFormat_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/vacation/calculate")
                        .param("avgSalary", "50000")
                        .param("vacationDays", "14")
                        .param("vacationStartDate", "2024/01/15"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void calculateVacationPay_WithStartDate_FutureDate_ReturnsOk() throws Exception {
        VacationPayResponse expectedResponse = new VacationPayResponse(new BigDecimal("16331.02"));
        LocalDate futureDate = LocalDate.now().plusMonths(1);
        String dateParam = futureDate.format(DateTimeFormatter.ISO_DATE);

        when(service.calculateVacationPay(any(BigDecimal.class), any(Integer.class), any(LocalDate.class)))
                .thenReturn(expectedResponse);

        mockMvc.perform(get("/api/vacation/calculate")
                        .param("avgSalary", "50000")
                        .param("vacationDays", "14")
                        .param("vacationStartDate", dateParam))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vacationPayAmount").value("16331.02"));
    }

    @Test
    void calculateVacationPay_WithStartDate_CustomValidator_InvalidDateRange() throws Exception {
        mockMvc.perform(get("/api/vacation/calculate")
                        .param("avgSalary", "50000")
                        .param("vacationDays", "14")
                        .param("vacationStartDate", "1999-12-31"))
                .andExpect(status().isBadRequest());
    }
}
