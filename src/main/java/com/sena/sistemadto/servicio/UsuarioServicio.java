package com.sena.sistemadto.servicio;

import com.sena.sistemadto.dto.UsuarioDTO;
import com.sena.sistemadto.entidad.Usuario;
import com.sena.sistemadto.repositorio.UsuarioRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class UsuarioServicio {

    @Autowired
    private UsuarioRepositorio repositorio;

    public Usuario registrarUsuario(Usuario usuario) {
        return repositorio.save(usuario);
    }

    public List<UsuarioDTO> listarUsuarios() {

        List<Usuario> usuarios = repositorio.findAll();
        List<UsuarioDTO> listaDTO = new ArrayList<UsuarioDTO>();

        for (int i = 0; i < usuarios.size(); i++) {

            Usuario usuario = usuarios.get(i);

            UsuarioDTO dto = new UsuarioDTO();
            dto.setNombre(usuario.getNombre());
            dto.setCorreo(usuario.getCorreo());
            dto.setRol(usuario.getRol());

            listaDTO.add(dto);
        }

        return listaDTO;
    }
}