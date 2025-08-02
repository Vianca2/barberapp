package com.barberapp.service;

import com.barberapp.model.*;
import com.barberapp.repository.CitaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CitaService {

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ServicioService servicioService;

    // Horarios de trabajo de la barbería
    private static final LocalTime HORA_APERTURA = LocalTime.of(8, 0);
    private static final LocalTime HORA_CIERRE = LocalTime.of(20, 0);

    // Agendar nueva cita
    public Cita agendarCita(Long clienteId, Long barberoId, Long servicioId, LocalDateTime fechaHora, String notas) throws Exception {
        // Validar datos básicos
        if (fechaHora == null) {
            throw new Exception("La fecha y hora son obligatorias");
        }

        // Buscar entidades
        Usuario cliente = usuarioService.buscarPorId(clienteId)
                .orElseThrow(() -> new Exception("Cliente no encontrado"));

        Usuario barbero = usuarioService.buscarPorId(barberoId)
                .orElseThrow(() -> new Exception("Barbero no encontrado"));

        Servicio servicio = servicioService.obtenerPorId(servicioId);

        // Validaciones de negocio
        validarCita(cliente, barbero, servicio, fechaHora);

        // Calcular fecha fin
        LocalDateTime fechaFin = fechaHora.plusMinutes(servicio.getDuracionMinutos());

        // Verificar disponibilidad del barbero
        if (citaRepository.existeConflictoHorario(barbero, fechaHora, fechaFin)) {
            throw new Exception("El barbero no está disponible en ese horario");
        }

        // Crear la cita
        Cita cita = new Cita(cliente, barbero, servicio, fechaHora);
        cita.setNotas(notas);

        return citaRepository.save(cita);
    }

    // Actualizar cita existente
    public Cita actualizarCita(Long citaId, Long barberoId, Long servicioId, LocalDateTime fechaHora, String notas) throws Exception {
        Cita cita = citaRepository.findById(citaId)
                .orElseThrow(() -> new Exception("Cita no encontrada"));

        if (cita.estaCompletada() || cita.estaCancelada()) {
            throw new Exception("No se puede modificar una cita completada o cancelada");
        }

        // Si se cambia barbero o servicio, buscar las nuevas entidades
        if (barberoId != null && !barberoId.equals(cita.getBarbero().getId())) {
            Usuario nuevoBarbero = usuarioService.buscarPorId(barberoId)
                    .orElseThrow(() -> new Exception("Barbero no encontrado"));
            cita.setBarbero(nuevoBarbero);
        }

        if (servicioId != null && !servicioId.equals(cita.getServicio().getId())) {
            Servicio nuevoServicio = servicioService.obtenerPorId(servicioId);
            cita.setServicio(nuevoServicio);
        }

        // Si se cambia la fecha/hora
        if (fechaHora != null && !fechaHora.equals(cita.getFechaHora())) {
            validarHorario(fechaHora);

            LocalDateTime fechaFin = fechaHora.plusMinutes(cita.getServicio().getDuracionMinutos());

            // Verificar disponibilidad excluyendo la cita actual
            if (citaRepository.existeConflictoHorarioExcluyendoCita(cita.getBarbero(), fechaHora, fechaFin, citaId)) {
                throw new Exception("El barbero no está disponible en ese horario");
            }

            cita.setFechaHora(fechaHora);
        }

        if (notas != null) {
            cita.setNotas(notas);
        }

        return citaRepository.save(cita);
    }

    // Confirmar cita
    public Cita confirmarCita(Long citaId) throws Exception {
        Cita cita = citaRepository.findById(citaId)
                .orElseThrow(() -> new Exception("Cita no encontrada"));

        if (!cita.estaProgramada()) {
            throw new Exception("Solo se pueden confirmar citas programadas");
        }

        cita.setEstado(EstadoCita.CONFIRMADA);
        return citaRepository.save(cita);
    }

    // Completar cita
    public Cita completarCita(Long citaId) throws Exception {
        Cita cita = citaRepository.findById(citaId)
                .orElseThrow(() -> new Exception("Cita no encontrada"));

        if (cita.estaCancelada()) {
            throw new Exception("No se puede completar una cita cancelada");
        }

        cita.setEstado(EstadoCita.COMPLETADA);
        return citaRepository.save(cita);
    }

    // Cancelar cita
    public Cita cancelarCita(Long citaId) throws Exception {
        Cita cita = citaRepository.findById(citaId)
                .orElseThrow(() -> new Exception("Cita no encontrada"));

        if (cita.estaCompletada()) {
            throw new Exception("No se puede cancelar una cita completada");
        }

        cita.setEstado(EstadoCita.CANCELADA);
        return citaRepository.save(cita);
    }

    // Marcar como no asistió
    public Cita marcarNoAsistio(Long citaId) throws Exception {
        Cita cita = citaRepository.findById(citaId)
                .orElseThrow(() -> new Exception("Cita no encontrada"));

        cita.setEstado(EstadoCita.NO_ASISTIO);
        return citaRepository.save(cita);
    }

    // Obtener citas de un cliente
    public List<Cita> obtenerCitasCliente(Long clienteId) {
        Usuario cliente = usuarioService.buscarPorId(clienteId).orElse(null);
        if (cliente == null) return List.of();
        return citaRepository.findByClienteOrderByFechaHoraDesc(cliente);
    }

    // Obtener citas de un barbero
    public List<Cita> obtenerCitasBarbero(Long barberoId) {
        Usuario barbero = usuarioService.buscarPorId(barberoId).orElse(null);
        if (barbero == null) return List.of();
        return citaRepository.findByBarberoOrderByFechaHoraAsc(barbero);
    }

    // Obtener citas del día para un barbero
    public List<Cita> obtenerCitasDelDia(Long barberoId, LocalDateTime fecha) {
        Usuario barbero = usuarioService.buscarPorId(barberoId).orElse(null);
        if (barbero == null) return List.of();
        return citaRepository.obtenerCitasDelDia(barbero, fecha);
    }

    // Obtener próximas citas de un cliente
    public List<Cita> obtenerProximasCitasCliente(Long clienteId) {
        Usuario cliente = usuarioService.buscarPorId(clienteId).orElse(null);
        if (cliente == null) return List.of();
        return citaRepository.obtenerProximasCitasCliente(cliente, LocalDateTime.now());
    }

    // Obtener próximas citas de un barbero
    public List<Cita> obtenerProximasCitasBarbero(Long barberoId) {
        Usuario barbero = usuarioService.buscarPorId(barberoId).orElse(null);
        if (barbero == null) return List.of();
        return citaRepository.obtenerProximasCitasBarbero(barbero, LocalDateTime.now());
    }

    // Buscar cita por ID
    public Optional<Cita> buscarPorId(Long id) {
        return citaRepository.findById(id);
    }

    // Obtener todas las citas por estado
    public List<Cita> obtenerCitasPorEstado(EstadoCita estado) {
        return citaRepository.findByEstadoOrderByFechaHoraAsc(estado);
    }

    // Verificar disponibilidad de barbero
    public boolean estaDisponible(Long barberoId, LocalDateTime fechaHora, Integer duracionMinutos) {
        Usuario barbero = usuarioService.buscarPorId(barberoId).orElse(null);
        if (barbero == null) return false;

        LocalDateTime fechaFin = fechaHora.plusMinutes(duracionMinutos);
        return !citaRepository.existeConflictoHorario(barbero, fechaHora, fechaFin);
    }

    // Obtener estadísticas
    public long contarCitasPorEstado(EstadoCita estado) {
        return citaRepository.countByEstado(estado);
    }

    // Validaciones privadas
    private void validarCita(Usuario cliente, Usuario barbero, Servicio servicio, LocalDateTime fechaHora) throws Exception {
        // Validar roles
        if (!cliente.esCliente()) {
            throw new Exception("El usuario no es un cliente válido");
        }

        if (!barbero.esBarbero()) {
            throw new Exception("El usuario no es un barbero válido");
        }

        // Validar que estén activos
        if (!cliente.getActivo()) {
            throw new Exception("El cliente no está activo");
        }

        if (!barbero.getActivo()) {
            throw new Exception("El barbero no está activo");
        }

        if (!servicio.getActivo()) {
            throw new Exception("El servicio no está disponible");
        }

        // Validar horario
        validarHorario(fechaHora);
    }

    private void validarHorario(LocalDateTime fechaHora) throws Exception {
        // No permitir citas en el pasado
        if (fechaHora.isBefore(LocalDateTime.now())) {
            throw new Exception("No se pueden agendar citas en el pasado");
        }

        // Validar horario de trabajo
        LocalTime hora = fechaHora.toLocalTime();
        if (hora.isBefore(HORA_APERTURA) || hora.isAfter(HORA_CIERRE)) {
            throw new Exception("La cita debe estar entre las " + HORA_APERTURA + " y las " + HORA_CIERRE);
        }

        // No permitir domingos (opcional, ajusta según tus necesidades)
        if (fechaHora.getDayOfWeek().getValue() == 7) {
            throw new Exception("No se atiende los domingos");
        }
    }
}