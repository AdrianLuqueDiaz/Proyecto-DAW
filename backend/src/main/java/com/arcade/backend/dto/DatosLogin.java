package com.arcade.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record DatosLogin(@NotBlank String alias, @NotBlank String contrasena) {
}
