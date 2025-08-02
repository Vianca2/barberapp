package com.barberapp.repository;

import com.barberapp.model.Cita;
import com.barberapp.model.EstadoCita;
import com.barberapp.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Long> {

    // Buscar citas por cliente
    List<Cita> findByClienteOrderByFechaHoraDesc(Usuario cliente);

    // Buscar citas por barbero
    List<Cita> findByBarberoOrderByFechaHoraAsc(Usuario barbero);

    // Buscar citas por estado
    List<Cita> findByEstadoOrderByFechaHoraAsc(EstadoCita estado);

    // Buscar citas por cliente y estado
    List<Cita> findByClienteAndEstadoOrderByFechaHoraDesc(Usuario cliente, EstadoCita estado);

    // Buscar citas por barbero y estado
    List<Cita> findByBarberoAndEstadoOrderByFechaHoraAsc(Usuario barbero, EstadoCita estado);

    // Buscar citas en un rango de fechas
    List<Cita> findByFechaHoraBetweenOrderByFechaHoraAsc(LocalDateTime fechaInicio, LocalDateTime fechaFin);

    // Buscar citas de un barbero en un rango de fechas
    List<Cita> findByBarberoAndFechaHoraBetweenOrderByFechaHoraAsc(Usuario barbero, LocalDateTime fechaInicio, LocalDateTime fechaFin);

    // Verificar si existe conflicto de horario para un barbero
    @Query("SELECT COUNT(c) > 0 FROM Cita c WHERE c.barbero = :barbero " +
            "AND c.estado IN ('PROGRAMADA', 'CONFIRMADA') " +
            "AND ((c.fechaHora <= :fechaInicio AND c.fechaFin > :fechaInicio) " +
            "OR (c.fechaHora < :fechaFin AND c.fechaFin >= :fechaFin) " +
            "OR (c.fechaHora >= :fechaInicio AND c.fechaFin <= :fechaFin))")
    boolean existeConflictoHorario(@Param("barbero") Usuario barbero,
                                   @Param("fechaInicio") LocalDateTime fechaInicio,
                                   @Param("fechaFin") LocalDateTime fechaFin);

    // Verificar conflicto excluyendo una cita específica (para actualizaciones)
    @Query("SELECT COUNT(c) > 0 FROM Cita c WHERE c.barbero = :barbero " +
            "AND c.id != :citaId " +
            "AND c.estado IN ('PROGRAMADA', 'CONFIRMADA') " +
            "AND ((c.fechaHora <= :fechaInicio AND c.fechaFin > :fechaInicio) " +
            "OR (c.fechaHora < :fechaFin AND c.fechaFin >= :fechaFin) " +
            "OR (c.fechaHora >= :fechaInicio AND c.fechaFin <= :fechaFin))")
    boolean existeConflictoHorarioExcluyendoCita(@Param("barbero") Usuario barbero,
                                                 @Param("fechaInicio") LocalDateTime fechaInicio,
                                                 @Param("fechaFin") LocalDateTime fechaFin,
                                                 @Param("citaId") Long citaId);

    // Obtener citas del día para un barbero
    @Query("SELECT c FROM Cita c WHERE c.barbero = :barbero " +
            "AND DATE(c.fechaHora) = DATE(:fecha) " +
            "AND c.estado IN ('PROGRAMADA', 'CONFIRMADA') " +
            "ORDER BY c.fechaHora ASC")
    List<Cita> obtenerCitasDelDia(@Param("barbero") Usuario barbero, @Param("fecha") LocalDateTime fecha);

    // Obtener próximas citas de un cliente
    @Query("SELECT c FROM Cita c WHERE c.cliente = :cliente " +
            "AND c.fechaHora >= :fechaActual " +
            "AND c.estado IN ('PROGRAMADA', 'CONFIRMADA') " +
            "ORDER BY c.fechaHora ASC")
    List<Cita> obtenerProximasCitasCliente(@Param("cliente") Usuario cliente, @Param("fechaActual") LocalDateTime fechaActual);

    // Obtener próximas citas de un barbero
    @Query("SELECT c FROM Cita c WHERE c.barbero = :barbero " +
            "AND c.fechaHora >= :fechaActual " +
            "AND c.estado IN ('PROGRAMADA', 'CONFIRMADA') " +
            "ORDER BY c.fechaHora ASC")
    List<Cita> obtenerProximasCitasBarbero(@Param("barbero") Usuario barbero, @Param("fechaActual") LocalDateTime fechaActual);

    // Contar citas por estado
    long countByEstado(EstadoCita estado);

    // Contar citas de un barbero por estado
    long countByBarberoAndEstado(Usuario barbero, EstadoCita estado);

    // Buscar citas por fecha específica
    @Query("SELECT c FROM Cita c WHERE DATE(c.fechaHora) = DATE(:fecha) ORDER BY c.fechaHora ASC")
    List<Cita> findByFecha(@Param("fecha") LocalDateTime fecha);

    // Obtener historial de citas de un cliente
    @Query("SELECT c FROM Cita c WHERE c.cliente = :cliente " +
            "AND c.estado = 'COMPLETADA' " +
            "ORDER BY c.fechaHora DESC")
    List<Cita> obtenerHistorialCliente(@Param("cliente") Usuario cliente);
}