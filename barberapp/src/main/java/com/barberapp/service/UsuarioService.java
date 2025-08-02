package com.barberapp.service;

import com.barberapp.model.Usuario;
import com.barberapp.model.Rol;
import com.barberapp.repository.UsuarioRepository;
import com.barberapp.utils.PasswordUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    // Registrar nuevo usuario
    public Usuario registrarUsuario(Usuario usuario) throws Exception {
        // Verificar si el correo ya existe
        if (usuarioRepository.existsByCorreo(usuario.getCorreo())) {
            throw new Exception("El correo electrónico ya está registrado");
        }

        // Validar datos
        validarDatosUsuario(usuario);

        // Encriptar contraseña
        String contrasenaEncriptada = PasswordUtils.encriptarPassword(usuario.getContrasena());
        usuario.setContrasena(contrasenaEncriptada);

        // Asegurar que el usuario esté activo
        usuario.setActivo(true);

        return usuarioRepository.save(usuario);
    }

    // Login de usuario
    public Optional<Usuario> autenticarUsuario(String correo, String contrasena) {
        String contrasenaEncriptada = PasswordUtils.encriptarPassword(contrasena);
        return usuarioRepository.findByCorreoAndContrasenaAndActivoTrue(correo, contrasenaEncriptada);
    }

    // Buscar usuario por correo
    public Optional<Usuario> buscarPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo);
    }

    // Buscar usuario por ID
    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    // Obtener todos los usuarios activos
    public List<Usuario> obtenerUsuariosActivos() {
        return usuarioRepository.findByActivoTrue();
    }

    // Obtener usuarios por rol
    public List<Usuario> obtenerUsuariosPorRol(Rol rol) {
        return usuarioRepository.findByRolAndActivoTrue(rol);
    }

    // Obtener todos los clientes
    public List<Usuario> obtenerClientes() {
        return usuarioRepository.findByRolAndActivoTrue(Rol.CLIENTE);
    }

    // Obtener todos los barberos
    public List<Usuario> obtenerBarberos() {
        return usuarioRepository.findByRolAndActivoTrue(Rol.BARBERO);
    }

    // Actualizar usuario
    public Usuario actualizarUsuario(Usuario usuario) throws Exception {
        if (usuario.getId() == null) {
            throw new Exception("ID de usuario requerido para actualización");
        }

        Optional<Usuario> usuarioExistente = usuarioRepository.findById(usuario.getId());
        if (usuarioExistente.isEmpty()) {
            throw new Exception("Usuario no encontrado");
        }

        validarDatosUsuario(usuario);
        return usuarioRepository.save(usuario);
    }

    // Desactivar usuario (eliminación suave)
    public void desactivarUsuario(Long id) throws Exception {
        Optional<Usuario> usuario = usuarioRepository.findById(id);
        if (usuario.isEmpty()) {
            throw new Exception("Usuario no encontrado");
        }

        Usuario u = usuario.get();
        u.setActivo(false);
        usuarioRepository.save(u);
    }

    // Cambiar contraseña
    public void cambiarContrasena(Long usuarioId, String nuevaContrasena) throws Exception {
        Optional<Usuario> usuario = usuarioRepository.findById(usuarioId);
        if (usuario.isEmpty()) {
            throw new Exception("Usuario no encontrado");
        }

        if (nuevaContrasena == null || nuevaContrasena.trim().length() < 6) {
            throw new Exception("La contraseña debe tener al menos 6 caracteres");
        }

        Usuario u = usuario.get();
        u.setContrasena(PasswordUtils.encriptarPassword(nuevaContrasena));
        usuarioRepository.save(u);
    }

    // Validar datos del usuario
    private void validarDatosUsuario(Usuario usuario) throws Exception {
        if (usuario.getNombreCompleto() == null || usuario.getNombreCompleto().trim().isEmpty()) {
            throw new Exception("El nombre completo es obligatorio");
        }

        if (usuario.getCorreo() == null || usuario.getCorreo().trim().isEmpty()) {
            throw new Exception("El correo electrónico es obligatorio");
        }

        if (!usuario.getCorreo().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new Exception("El formato del correo electrónico no es válido");
        }

        if (usuario.getContrasena() == null || usuario.getContrasena().length() < 6) {
            throw new Exception("La contraseña debe tener al menos 6 caracteres");
        }

        if (usuario.getRol() == null) {
            throw new Exception("El rol es obligatorio");
        }
    }

    // Contar usuarios por rol
    public long contarUsuariosPorRol(Rol rol) {
        return usuarioRepository.countByRol(rol);
    }

    // Buscar usuarios por nombre
    public List<Usuario> buscarPorNombre(String nombre) {
        return usuarioRepository.findByNombreCompletoContainingIgnoreCaseAndActivoTrue(nombre);
    }
}