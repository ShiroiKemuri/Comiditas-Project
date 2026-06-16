package co.edu.uvpalmira.urss.Backend.BusinessLogic;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import co.edu.uvpalmira.urss.Backend.DTO.LoginRequest;
import co.edu.uvpalmira.urss.Backend.DTO.LoginResponse;
import co.edu.uvpalmira.urss.Backend.IRepository.AdminRepo;
import co.edu.uvpalmira.urss.Backend.Model.Admin;
import co.edu.uvpalmira.urss.Backend.Utilities.JwtUtil;

@Service
public class AuthService {

    @Autowired
    private AdminRepo administradorRepo;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private PasswordEncoder passwordEncoder;

    public LoginResponse autenticar(LoginRequest request) {
        // 1. SOLUCIÓN CRÍTICA: Cambiamos .getUser() por .getUsername() para alinearnos con el DTO y el Frontend
        String username = request.getUsername();

        Admin admin = administradorRepo.findByUsuario(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Controlar si la cuenta está bloqueada
        if (admin.getAccountLockedUntil() != null && admin.getAccountLockedUntil().isAfter(LocalDateTime.now())) {
            throw new RuntimeException("La cuenta está bloqueada temporalmente. Inténtelo más tarde.");
        }

        // Validar contraseña con el Hash de BCrypt
        if (passwordEncoder.matches(request.getPassword(), admin.getPassword())) {
            admin.setFailedLoginAttempts(0);
            admin.setAccountLockedUntil(null);
            administradorRepo.save(admin);

            String token = jwtUtil.generarToken(admin.getUsuario());
            return new LoginResponse(token, "Autenticación exitosa");
        }

        // 2. PROTECCIÓN CONTROL DE NULOS: Si failedLoginAttempts viene de la DB como [null], lo tratamos como 0
        int intentosActuales = admin.getFailedLoginAttempts();
        intentosActuales++;
        
        admin.setFailedLoginAttempts(intentosActuales);

        if (intentosActuales >= 3) {
            admin.setAccountLockedUntil(LocalDateTime.now().plusMinutes(20));
            administradorRepo.save(admin);
            throw new RuntimeException("Contraseña incorrecta. La cuenta ha sido bloqueada por 20 minutos.");
        }
        
        administradorRepo.save(admin);
        throw new RuntimeException("Contraseña incorrecta.");
    }
}