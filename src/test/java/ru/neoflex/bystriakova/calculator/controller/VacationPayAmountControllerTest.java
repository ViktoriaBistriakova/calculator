package ru.neoflex.bystriakova.calculator.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.neoflex.bystriakova.calculator.service.VacationPayAmountServiceImpl;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VacationPayAmountController.class)
class VacationPayAmountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private VacationPayAmountServiceImpl service;

    @Test
    void validParameters_ReturnsOk() throws Exception {
        mockMvc.perform(get("/api/vacation/calculate")
                        .param("avgSalary", "10000")
                        .param("vacationDays", "14"))
                .andExpect(status().isOk());
    }

    @Test
    void missingSalary_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/vacation/calculate")
                        .param("vacationDays", "14"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void missingVacationDays_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/vacation/calculate")
                        .param("avgSalary", "50000"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void negativeSalary_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/vacation/calculate")
                        .param("avgSalary", "-1000")
                        .param("vacationDays", "14"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.message").value("Salary must be positive"));
    }

    @Test
    void zeroSalary_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/vacation/calculate")
                        .param("avgSalary", "0")
                        .param("vacationDays", "14"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Salary must be positive"));
    }

    @Test
    void tooFewVacationDays_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/vacation/calculate")
                        .param("avgSalary", "50000")
                        .param("vacationDays", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Minimum 1 day of vacation"));
    }

    @Test
    void tooManyVacationDays_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/vacation/calculate")
                        .param("avgSalary", "50000")
                        .param("vacationDays", "61"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Maximum 60 days of vacation"));
    }

    @Test
    void invalidSalaryType_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/vacation/calculate")
                        .param("avgSalary", "not_a_number")
                        .param("vacationDays", "14"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid Parameter Type"))
                .andExpect(jsonPath("$.message").value("Parameter 'avgSalary' should be of type BigDecimal"));
    }

    @Test
    void invalidDaysType_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/vacation/calculate")
                        .param("avgSalary", "50000")
                        .param("vacationDays", "not_a_number"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid Parameter Type"))
                .andExpect(jsonPath("$.message").value("Parameter 'vacationDays' should be of type Integer"));
    }
}
