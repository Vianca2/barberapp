package com.barberapp;

import com.barberapp.model.Usuario;
import com.barberapp.model.Rol;
import com.barberapp.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BarberappApplication implements CommandLineRunner {

	@Autowired
	private UsuarioService usuarioService;

	public static void main(String[] args) {
		SpringApplication.run(BarberappApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		// Crear usuarios de prueba al iniciar la aplicación
		crearUsuariosDePrueba();
	}

	private void crearUsuariosDePrueba() {
		try {
			// Verificar si ya existen usuarios
			if (usuarioService.contarUsuariosPorRol(Rol.BARBERO) == 0) {
				// Crear barbero de prueba
				Usuario barbero = new Usuario();
				barbero.setNombreCompleto("Carlos Martínez");
				barbero.setCorreo("barbero@barberapp.com");
				barbero.setContrasena("123456");
				barbero.setRol(Rol.BARBERO);
				usuarioService.registrarUsuario(barbero);

				System.out.println("✅ Barbero de prueba creado:");
				System.out.println("   Email: barbero@barberapp.com");
				System.out.println("   Contraseña: 123456");
			}

			if (usuarioService.contarUsuariosPorRol(Rol.CLIENTE) == 0) {
				// Crear cliente de prueba
				Usuario cliente = new Usuario();
				cliente.setNombreCompleto("Juan Pérez");
				cliente.setCorreo("cliente@barberapp.com");
				cliente.setContrasena("123456");
				cliente.setRol(Rol.CLIENTE);
				usuarioService.registrarUsuario(cliente);

				System.out.println("✅ Cliente de prueba creado:");
				System.out.println("   Email: cliente@barberapp.com");
				System.out.println("   Contraseña: 123456");
			}

			System.out.println("\n🚀 BarberApp iniciado correctamente!");
			System.out.println("📝 Accede a: http://localhost:8080/auth/login");
			System.out.println("🗄️  Base de datos MySQL: barberapp");
			System.out.println("📊 Usuarios de prueba disponibles:");
			System.out.println("   👨‍💼 Barbero: barbero@barberapp.com / 123456");
			System.out.println("   👤 Cliente: cliente@barberapp.com / 123456");
			System.out.println("   🔧 Admin: admin@barberapp.com / admin123");

		} catch (Exception e) {
			System.out.println("ℹ️  Los usuarios de prueba ya existen o hubo un error: " + e.getMessage());
		}
	}
}