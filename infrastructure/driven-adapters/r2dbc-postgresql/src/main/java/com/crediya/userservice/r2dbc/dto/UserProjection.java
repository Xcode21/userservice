package com.crediya.userservice.r2dbc.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record UserProjection(
         UUID id,
         String nombres,
         String apellidos,
         LocalDate fechaNacimiento,
         String direccion,
         String telefono,
         String email,
         String documento,
         BigDecimal salarioBase,
         LocalDateTime fechaCreacion,
         String rolNombre
) {}