package com.arcade.backend.entidades;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "sesiones")
public class Sesion {

    @Id
    @Column(length = 36)
    private String token;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDateTime caduca;

    public Sesion() {}

    public Sesion(String token, Usuario usuario, LocalDateTime caduca) {
        this.token = token;
        this.usuario = usuario;
        this.caduca = caduca;
    }

    public String getToken() { return token; }
    public Usuario getUsuario() { return usuario; }
    public LocalDateTime getCaduca() { return caduca; }
}
