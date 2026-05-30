package com.sena.sistemadto.controlador;

import com.sena.sistemadto.dto.UsuarioDTO;
import com.sena.sistemadto.entidad.Usuario;
import com.sena.sistemadto.servicio.UsuarioServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioControlador {

    @Autowired
    private UsuarioServicio servicio;

    @PostMapping
    public Usuario registrar(@RequestBody Usuario usuario) {
        return servicio.registrarUsuario(usuario);
    }

    @GetMapping
    public List<UsuarioDTO> listar() {
        return servicio.listarUsuarios();
    }
}