package com.crediya.userservice.api.mapper;


import com.crediya.userservice.api.dto.CreateUserRequest;
import com.crediya.userservice.api.dto.UserResponse;
import com.crediya.userservice.model.user.User;
import com.crediya.userservice.usecase.registeruser.command.RegisterUserCommand;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        uses = {EmailMapper.class, SalaryMapper.class, RolMapper.class},
        unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserDTOMapper  {
    RegisterUserCommand toCommand(CreateUserRequest request);

    /*@Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "email", qualifiedByName = "stringToEmail")
    @Mapping(target = "baseSalary", qualifiedByName = "bigDecimalToSalary")
    @Mapping(target = "rol", qualifiedByName = "integerToRol")
    User toDomain(CreateUserRequest request);*/

    @Mapping(target = "email", qualifiedByName = "emailToString")
    @Mapping(target = "baseSalary", qualifiedByName = "salaryToBigDecimal")
    @Mapping(target = "rol",source = "user.rol",qualifiedByName = "rolToString")
    UserResponse toResponse(User user);
}
