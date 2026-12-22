package com.arcade.backend.repositorios;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.arcade.backend.entidades.Sesion;

@Repository
public interface SesionRepositorio extends JpaRepository<Sesion, String> {

    @Transactional
    void deleteByCaducaBefore(LocalDateTime fecha);
}
