package com.crediya.userservice.model.user.vo;

import com.crediya.userservice.model.user.exception.ValidationException;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@EqualsAndHashCode
public class Salary {
    
    private static final BigDecimal MIN_SALARY = BigDecimal.ZERO;
    private static final BigDecimal MAX_SALARY = new BigDecimal("15000000");
    
    private final BigDecimal value;
    
    public Salary(BigDecimal salary) {
        if (salary == null) {
            throw ValidationException.invalidUserData("Salary cannot be null");
        }
        
        if (salary.compareTo(MIN_SALARY) <= 0) {
            throw ValidationException.invalidSalaryRange(salary.doubleValue());
        }
        
        if (salary.compareTo(MAX_SALARY) > 0) {
            throw ValidationException.invalidSalaryRange(salary.doubleValue());
        }
        
        this.value = salary;
    }
    
    public Salary(String salaryString) {
        this(new BigDecimal(salaryString));
    }
    
    public Salary(double salaryDouble) {
        this(BigDecimal.valueOf(salaryDouble));
    }
    
    @Override
    public String toString() {
        return value.toString();
    }
}