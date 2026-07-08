package com.ipartek.controller.api;

import java.util.Map;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ipartek.config.JwtUtil;
import com.ipartek.model.Usuario;
import com.ipartek.service.UsuarioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Auth", description = "Autenticación y autorización")
@Validated
public class AuthController {

    @Autowired
    private UsuarioService usuarioServ;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    @Operation(summary = "Login con credenciales", description = "Valida usuario y contraseña, devuelve JWT token")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Login exitoso, devuelve token",
                content = { @Content(mediaType = "application/json", schema = @Schema(example = "{\"token\": \"eyJhbGc...\", \"usuario\": {\"id\": 1, \"username\": \"admin\", \"role\": \"ADMIN\"}}"))}),
        @ApiResponse(responseCode = "400", description = "Faltan credenciales"),
        @ApiResponse(responseCode = "401", description = "Credenciales inválidas"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<?> login(@Valid @RequestBody com.ipartek.dto.AuthRequest creds) {
        try {
            String username = creds.getUsername();
            String password = creds.getPassword();

            if (username == null || password == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("username and password required");
            }

            Usuario u = usuarioServ.validateCredentials(username, password);
            if (u == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
            }

            String token = jwtUtil.generateToken(u.getUsername(), u.getRole());

            u.setPassword(null);
            Map<String, Object> response = Map.of(
                "token", token,
                "usuario", u
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/register")
    @Operation(summary = "Registrar nuevo usuario", description = "Crea un nuevo usuario con rol por defecto USUARIO")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Usuario creado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o usuario ya existe"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<?> register(@Valid @RequestBody com.ipartek.dto.AuthRequest body) {
        try {
            String username = body.getUsername();
            String password = body.getPassword();

            if (username == null || username.isBlank() || password == null || password.isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("username and password required");
            }

            if (usuarioServ.findByUsername(username) != null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("username already exists");
            }

            Usuario u = new Usuario();
            u.setUsername(username);
            u.setPassword(password);
            u.setRole("USUARIO");

            Usuario saved = usuarioServ.save(u);
            saved.setPassword(null);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}