package co.edu.uvpalmira.urss.Backend.Controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.edu.uvpalmira.urss.Backend.BusinessLogic.AuthService;
import co.edu.uvpalmira.urss.Backend.DTO.LoginResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import static net.logstash.logback.argument.StructuredArguments.kv;

@RestController
@Tag(name = "Auth Controller", description = "Manejo de autenticación de administradores")
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthService authService;

    @Operation(summary = "Iniciar sesión", description = "Permite a un administrador iniciar sesión y obtener un token JWT")
    @ApiResponse(responseCode = "200", description = "Autenticación exitosa", content = @Content(mediaType = "application/json", schema = @Schema(implementation = LoginResponse.class)))
    @ApiResponse(responseCode = "401", description = "Credenciales inválidas", content = @Content(mediaType = "text/plain"))
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody co.edu.uvpalmira.urss.Backend.DTO.LoginRequest request) {
        try {
            co.edu.uvpalmira.urss.Backend.DTO.LoginResponse response = authService.autenticar(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            // 
            logger.warn("Fallo de autenticación", 
                kv("event_type", "SECURITY_AUTH_FAILURE"),
                kv("target_user", request.getUsername()), 
                kv("severity", "HIGH"),
                kv("reason", e.getMessage())
            );
            return ResponseEntity.status(401).body(e.getMessage());
        }
    }
}