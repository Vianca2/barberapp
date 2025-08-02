package com.barberapp.repository;

import com.barberapp.model.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServicioRepository extends JpaRepository<Servicio, Long> {

    // Buscar servicios activos
    List<Servicio> findByActivoTrueOrderByNombreAsc();

    // Buscar por nombre
    Optional<Servicio> findByNombreAndActivoTrue(String nombre);

    // Buscar servicios por nombre (contiene)
    List<Servicio> findByNombreContainingIgnoreCaseAndActivoTrue(String nombre);

    // Verificar si existe por nombre
    boolean existsByNombreAndActivoTrue(String nombre);

    // Contar servicios activos
    long countByActivoTrue();
}