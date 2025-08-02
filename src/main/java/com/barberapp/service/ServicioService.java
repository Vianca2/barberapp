package com.barberapp.service;

import com.barberapp.model.Servicio;
import com.barberapp.repository.ServicioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ServicioService {

    @Autowired
    private ServicioRepository servicioRepository;

    // Crear nuevo servicio
    public Servicio crearServicio(Servicio servicio) throws Exception {
        validarServicio(servicio);

        // Verificar si ya existe un servicio con ese nombre
        if (servicioRepository.existsByNombreAndActivoTrue(servicio.getNombre())) {
            throw new Exception("Ya existe un servicio con ese nombre");
        }

        servicio.setActivo(true);
        return servicioRepository.save(servicio);
    }

    // Actualizar servicio
    public Servicio actualizarServicio(Servicio servicio) throws Exception {
        if (servicio.getId() == null) {
            throw new Exception("ID de servicio requerido para actualización");
        }

        Optional<Servicio> servicioExistente = servicioRepository.findById(servicio.getId());
        if (servicioExistente.isEmpty()) {
            throw new Exception("Servicio no encontrado");
        }

        validarServicio(servicio);

        // Verificar nombre duplicado (excluyendo el servicio actual)
        Optional<Servicio> servicioConMismoNombre = servicioRepository.findByNombreAndActivoTrue(servicio.getNombre());
        if (servicioConMismoNombre.isPresent() && !servicioConMismoNombre.get().getId().equals(servicio.getId())) {
            throw new Exception("Ya existe otro servicio con ese nombre");
        }

        return servicioRepository.save(servicio);
    }

    // Obtener servicio por ID (corregido)
    public Servicio obtenerPorId(Long id) throws Exception {
        return servicioRepository.findById(id)
                .orElseThrow(() -> new Exception("Servicio no encontrado"));
    }

    // Validar datos del servicio (corregido)
    private void validarServicio(Servicio servicio) throws Exception {
        if (servicio.getNombre() == null || servicio.getNombre().trim().isEmpty()) {
            throw new Exception("El nombre del servicio es obligatorio");
        }

        if (servicio.getDuracionMinutos() == null || servicio.getDuracionMinutos() <= 0) {
            throw new Exception("La duración debe ser mayor a cero");
        }

        if (servicio.getPrecio() == null || servicio.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
            throw new Exception("El precio debe ser mayor a cero");
        }
    }

    // Otros métodos que puedas necesitar
    public List<Servicio> listarServiciosActivos() {
        return servicioRepository.findByActivoTrueOrderByNombreAsc();
    }

    public Optional<Servicio> buscarPorNombre(String nombre) {
        return servicioRepository.findByNombreAndActivoTrue(nombre);
    }
}
