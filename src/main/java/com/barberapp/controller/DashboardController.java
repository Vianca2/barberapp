package com.barberapp.controller;

import com.barberapp.model.Usuario;
import com.barberapp.model.Rol;
import com.barberapp.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping("")
    public String dashboard(HttpSession session, Model model) {
        // Verificar si el usuario está logueado
        Usuario usuarioLogueado = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuarioLogueado == null) {
            return "redirect:/auth/login";
        }

        // Agregar información del usuario al modelo
        model.addAttribute("usuario", usuarioLogueado);

        // Agregar estadísticas según el rol
        if (usuarioLogueado.esBarbero()) {
            // Estadísticas para barberos
            long totalClientes = usuarioService.contarUsuariosPorRol(Rol.CLIENTE);
            long totalBarberos = usuarioService.contarUsuariosPorRol(Rol.BARBERO);

            model.addAttribute("totalClientes", totalClientes);
            model.addAttribute("totalBarberos", totalBarberos);
            model.addAttribute("vistaRol", "barbero");

            return "dashboard/barbero-dashboard";
        } else {
            // Estadísticas para clientes
            long totalBarberos = usuarioService.contarUsuariosPorRol(Rol.BARBERO);
            model.addAttribute("totalBarberos", totalBarberos);
            model.addAttribute("vistaRol", "cliente");

            return "dashboard/cliente-dashboard.html";
        }
    }

    @GetMapping("/perfil")
    public String perfil(HttpSession session, Model model) {
        Usuario usuarioLogueado = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuarioLogueado == null) {
            return "redirect:/auth/login";
        }

        model.addAttribute("usuario", usuarioLogueado);
        return "dashboard/perfil";
    }
}