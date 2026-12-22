package com.arcade.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

// lo que se puede mandar al registrarse, el rol no esta para que nadie se haga admin
public record DatosRegistro(
        @NotBlank String alias,
        @NotBlank @Email(message = "El formato del correo no es válido") String correo,
        @NotBlank String contrasena) {
}
