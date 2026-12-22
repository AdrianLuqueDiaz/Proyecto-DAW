package com.arcade.backend.config;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.arcade.backend.entidades.Sesion;
import com.arcade.backend.entidades.Usuario;
import com.arcade.backend.repositorios.SesionRepositorio;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// mira el token de cada peticion para saber que usuario la hace
public class FiltroSesion extends OncePerRequestFilter {

    private final SesionRepositorio sesiones;

    public FiltroSesion(SesionRepositorio sesiones) {
        this.sesiones = sesiones;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String cabecera = request.getHeader("Authorization");

        if (cabecera != null && cabecera.startsWith("Bearer ")) {
            Sesion sesion = sesiones.findById(cabecera.substring(7)).orElse(null);

            if (sesion != null && sesion.getCaduca().isAfter(LocalDateTime.now())) {
                Usuario usuario = sesion.getUsuario();
                var rol = new SimpleGrantedAuthority("ROLE_" + usuario.getRol());
                SecurityContextHolder.getContext().setAuthentication(
                        new UsernamePasswordAuthenticationToken(usuario.getAlias(), sesion.getToken(), List.of(rol)));
            }
        }

        chain.doFilter(request, response);
    }
}
