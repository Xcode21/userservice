package com.crediya.userservice.r2dbc.mapper;

import com.crediya.userservice.model.user.vo.Salary;
import org.mapstruct.Mapper;
import org.mapstruct.Named;

import java.math.BigDecimal;

@Mapper(componentModel = "spring")
public interface EntitySalaryMapper {
    
    @Named("bigDecimalToSalary")
    default Salary bigDecimalToSalary(BigDecimal amount) {
        return amount != null ? new Salary(amount) : null;
    }

    @Named("salaryToBigDecimal")
    default BigDecimal salaryToBigDecimal(Salary salary) {
        return salary != null ? salary.getValue() : null;
    }
}