package com.crediya.userservice.api.mapper;

import com.crediya.userservice.model.user.exception.ValidationException;
import com.crediya.userservice.model.user.vo.Salary;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import java.math.BigDecimal;

@Mapper(componentModel = "spring")
public interface SalaryMapper {
    @Named("bigDecimalToSalary")
    default Salary bigDecimalToSalary(BigDecimal amount) {
        try {
            return amount != null ? new Salary(amount) : null;
        } catch (IllegalArgumentException e) {
            throw ValidationException.invalidUserData("Salario inválido: " + amount);
        }
    }

    @Named("salaryToBigDecimal")
    default BigDecimal salaryToBigDecimal(Salary salary) {
        return salary != null ? salary.getValue() : null;
    }
}
