
 CREATE TABLE IF NOT EXISTS users (
     id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
     nombres VARCHAR(100) NOT NULL,
     apellidos VARCHAR(100) NOT NULL,
     fecha_nacimiento DATE NOT NULL,
     direccion VARCHAR(255) NOT NULL,
     telefono VARCHAR(15) NOT NULL,
     email VARCHAR(100) NOT NULL UNIQUE,
     documento VARCHAR(20) NOT NULL UNIQUE,
     salario_base DECIMAL(12,3) NOT NULL,
     fecha_creacion TIMESTAMP NOT NULL,
     fecha_actualizacion TIMESTAMP NOT NULL
 );