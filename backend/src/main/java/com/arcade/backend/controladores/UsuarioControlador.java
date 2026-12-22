package com.arcade.backend.controladores;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.arcade.backend.dto.DatosLogin;
import com.arcade.backend.dto.DatosRegistro;
import com.arcade.backend.dto.RespuestaLogin;
import com.arcade.backend.entidades.Sesion;
import com.arcade.backend.entidades.Usuario;
import com.arcade.backend.repositorios.SesionRepositorio;
import com.arcade.backend.repositorios.UsuarioRepositorio;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioControlador {

    // lo maximo que se puede ganar en una partida (Logic Slots, 8 parejas a 250)
    private static final int MAX_BYTES_PARTIDA = 2000;
    private static final int DIAS_SESION = 7;

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private SesionRepositorio sesionRepositorio;

    @GetMapping
    public List<Usuario> obtenerTodos() {
        return usuarioRepositorio.findAll();
    }

    @GetMapping("/clasificacion")
    public List<Usuario> obtenerClasificacion() {
        List<Usuario> lista = usuarioRepositorio.findAll();
        
        lista.sort((u1, u2) -> u2.getSaldoBytes().compareTo(u1.getSaldoBytes()));
        
        return lista;
    }

    @PutMapping("/{alias}/bytes")
    public ResponseEntity<Usuario> actualizarBytes(@PathVariable String alias, @RequestParam int cantidad,
            Authentication sesion) {
        // cada uno solo puede tocar su saldo
        if (!alias.equals(sesion.getName())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        if (cantidad > MAX_BYTES_PARTIDA) {
            return ResponseEntity.badRequest().build();
        }

        Usuario usuario = usuarioRepositorio.findByAlias(alias).orElse(null);
        
        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }
        
        // calculo del saldo
        int nuevoSaldo = usuario.getSaldoBytes() + cantidad;
        
        // si se queda a menos de 10 puntos se le suma 100 automaticamente
        if (nuevoSaldo < 10) {
            nuevoSaldo = 100;
        }
        
        //  saldo final al usuario
        usuario.setSaldoBytes(nuevoSaldo);
        
        // Suma 1 cada partida jugada
        usuario.setPartidasJugadas(usuario.getPartidasJugadas() + 1);
        
        usuarioRepositorio.save(usuario);
        return ResponseEntity.ok(usuario);
    }

    @PostMapping("/registro")
    public ResponseEntity<Usuario> registrar(@Valid @RequestBody DatosRegistro datos) {
        if (usuarioRepositorio.findByAlias(datos.alias()).isPresent()
                || usuarioRepositorio.findByCorreo(datos.correo()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setAlias(datos.alias());
        nuevoUsuario.setCorreo(datos.correo());
        nuevoUsuario.setContrasena(passwordEncoder.encode(datos.contrasena()));

        return ResponseEntity.ok(usuarioRepositorio.save(nuevoUsuario));
    }

    @PostMapping("/login")
    public ResponseEntity<RespuestaLogin> login(@Valid @RequestBody DatosLogin datos) {
        Usuario usuario = usuarioRepositorio.findByAlias(datos.alias()).orElse(null);

        if (usuario == null || !passwordEncoder.matches(datos.contrasena(), usuario.getContrasena())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // el invitado empieza siempre con el saldo inicial
        if (usuario.getAlias().equals("invitado")) {
            reiniciar(usuario);
        }

        sesionRepositorio.deleteByCaducaBefore(LocalDateTime.now());

        String token = UUID.randomUUID().toString();
        sesionRepositorio.save(new Sesion(token, usuario, LocalDateTime.now().plusDays(DIAS_SESION)));

        return ResponseEntity.ok(new RespuestaLogin(token, usuario.getAlias(), usuario.getSaldoBytes(),
                usuario.getPartidasJugadas(), usuario.getRol()));
    }

    @PostMapping("/logout")
    public void logout(Authentication sesion) {
        sesionRepositorio.deleteById(sesion.getCredentials().toString());

        // al salir se reinicia para que el siguiente invitado empiece de cero
        if (sesion.getName().equals("invitado")) {
            usuarioRepositorio.findByAlias("invitado").ifPresent(this::reiniciar);
        }
    }

    private void reiniciar(Usuario usuario) {
        usuario.setSaldoBytes(1000);
        usuario.setPartidasJugadas(0);
        usuarioRepositorio.save(usuario);
    }
}
