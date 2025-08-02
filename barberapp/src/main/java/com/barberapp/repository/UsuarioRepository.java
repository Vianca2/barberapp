package com.barberapp.repository;

import com.barberapp.model.Usuario;
import com.barberapp.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Buscar usuario por correo
    Optional<Usuario> findByCorreo(String correo);

    // Verificar si existe un usuario con el correo
    boolean existsByCorreo(String correo);

    // Buscar usuarios por rol
    List<Usuario> findByRol(Rol rol);

    // Buscar usuarios activos
    List<Usuario> findByActivoTrue();

    // Buscar usuarios por rol y activos
    List<Usuario> findByRolAndActivoTrue(Rol rol);

    // Buscar por correo y contraseña para login
    @Query("SELECT u FROM Usuario u WHERE u.correo = :correo AND u.contrasena = :contrasena AND u.activo = true")
    Optional<Usuario> findByCorreoAndContrasenaAndActivoTrue(@Param("correo") String correo, @Param("contrasena") String contrasena);

    // Contar usuarios por rol
    long countByRol(Rol rol);

    // Buscar usuarios por nombre (búsqueda parcial)
    @Query("SELECT u FROM Usuario u WHERE LOWER(u.nombreCompleto) LIKE LOWER(CONCAT('%', :nombre, '%')) AND u.activo = true")
    List<Usuario> findByNombreCompletoContainingIgnoreCaseAndActivoTrue(@Param("nombre") String nombre);
}