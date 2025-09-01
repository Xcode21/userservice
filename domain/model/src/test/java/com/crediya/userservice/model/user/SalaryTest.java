package com.crediya.userservice.model.user;

import com.crediya.userservice.model.user.vo.Salary;
import com.crediya.userservice.model.user.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

public class SalaryTest {

    @Test
    void shouldCreateSalaryWhenAmountIsValid() {
        Salary salary = new Salary(BigDecimal.valueOf(1500));
        assertThat(salary.getValue()).isEqualByComparingTo("1500");
    }

    @Test
    void shouldFailWhenSalaryIsNull() {
        assertThatThrownBy(() -> new Salary((BigDecimal) null))
                .isInstanceOf(ValidationException.class)
                .hasMessage("Invalid user data provided: Salary cannot be null");
    }

    @Test
    void shouldFailWhenSalaryIsZeroOrNegative() {
        assertThatThrownBy(() -> new Salary(BigDecimal.ZERO))
                .isInstanceOf(ValidationException.class)
                .hasMessage("Salary must be between 0 and 15,000,000: 0.00.");

        assertThatThrownBy(() -> new Salary(BigDecimal.valueOf(-1)))
                .isInstanceOf(ValidationException.class)
                .hasMessage("Salary must be between 0 and 15,000,000: -1.00.");
    }

    @Test
    void shouldFailWhenSalaryExceedsMaximum() {
        assertThatThrownBy(() -> new Salary(BigDecimal.valueOf(20_000_000)))
                .isInstanceOf(ValidationException.class)
                .hasMessage("Salary must be between 0 and 15,000,000: 20000000.00.");
    }

}
