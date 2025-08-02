package com.barberapp.controller;

import com.barberapp.model.Usuario;
import com.barberapp.model.Rol;
import com.barberapp.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UsuarioService usuarioService;

    // Mostrar página de login
    @GetMapping("/login")
    public String mostrarLogin(Model model, HttpSession session) {
        // Si ya está logueado, redirigir al dashboard
        if (session.getAttribute("usuarioLogueado") != null) {
            return "redirect:/dashboard";
        }
        return "auth/login";
    }

    // Procesar login
    @PostMapping("/login")
    public String procesarLogin(@RequestParam String correo,
                                @RequestParam String contrasena,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        try {
            Optional<Usuario> usuarioOpt = usuarioService.autenticarUsuario(correo, contrasena);

            if (usuarioOpt.isPresent()) {
                Usuario usuario = usuarioOpt.get();

                // Guardar usuario en sesión
                session.setAttribute("usuarioLogueado", usuario);
                session.setAttribute("usuarioId", usuario.getId());
                session.setAttribute("usuarioNombre", usuario.getNombreCompleto());
                session.setAttribute("usuarioRol", usuario.getRol().toString());

                // Mensaje de bienvenida
                redirectAttributes.addFlashAttribute("mensaje",
                        "¡Bienvenido " + usuario.getNombreCompleto() + "!");
                redirectAttributes.addFlashAttribute("tipoMensaje", "success");

                return "redirect:/dashboard";
            } else {
                redirectAttributes.addFlashAttribute("error",
                        "Credenciales incorrectas. Verifique su correo y contraseña.");
                redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
                return "redirect:/auth/login";
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Error al procesar el login: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
            return "redirect:/auth/login";
        }
    }

    // Mostrar página de registro
    @GetMapping("/registro")
    public String mostrarRegistro(Model model, HttpSession session) {
        // Si ya está logueado, redirigir al dashboard
        if (session.getAttribute("usuarioLogueado") != null) {
            return "redirect:/dashboard";
        }

        model.addAttribute("usuario", new Usuario());
        model.addAttribute("roles", Rol.values());
        return "auth/registro";
    }

    // Procesar registro
    @PostMapping("/registro")
    public String procesarRegistro(@Valid @ModelAttribute Usuario usuario,
                                   BindingResult bindingResult,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {

        // Si hay errores de validación, mostrar el formulario nuevamente
        if (bindingResult.hasErrors()) {
            model.addAttribute("roles", Rol.values());
            return "auth/registro";
        }

        try {
            Usuario usuarioRegistrado = usuarioService.registrarUsuario(usuario);

            redirectAttributes.addFlashAttribute("mensaje",
                    "¡Registro exitoso! Ahora puedes iniciar sesión con tu cuenta.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");

            return "redirect:/auth/login";

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("tipoMensaje", "danger");
            model.addAttribute("roles", Rol.values());
            return "auth/registro";
        }
    }

    // Logout
    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        // Limpiar la sesión
        session.invalidate();

        redirectAttributes.addFlashAttribute("mensaje",
                "Has cerrado sesión correctamente.");
        redirectAttributes.addFlashAttribute("tipoMensaje", "info");

        return "redirect:/auth/login";
    }

    // Verificar disponibilidad de correo (AJAX)
    @GetMapping("/verificar-correo")
    @ResponseBody
    public boolean verificarCorreo(@RequestParam String correo) {
        return !usuarioService.buscarPorCorreo(correo).isPresent();
    }

    // Página principal - redirigir al login
    @GetMapping("/")
    public String inicio() {
        return "redirect:/auth/login";
    }
}