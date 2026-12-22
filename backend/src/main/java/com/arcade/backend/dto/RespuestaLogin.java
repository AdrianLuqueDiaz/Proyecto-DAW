package com.arcade.backend.dto;

public record RespuestaLogin(String token, String alias, Integer saldoBytes, Integer partidasJugadas, String rol) {
}
