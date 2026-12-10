package cl.duoc.kaijuapp_backend.auth.controller;

import cl.duoc.kaijuapp_backend.auth.dto.*;
import cl.duoc.kaijuapp_backend.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Registro público, inicio de sesión con emisión de JWT y consulta del perfil autenticado")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Registra un nuevo usuario",
            description = "Crea una cuenta con contraseña hasheada en BCrypt. El rol inicial es asignado exclusivamente por el servidor."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario registrado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o formato de correo no permitido", content = @Content),
            @ApiResponse(responseCode = "409", description = "El correo ya se encuentra registrado", content = @Content)
    })
    public UsuarioResponse registrar(@Valid @RequestBody RegistroRequest request) {
        return authService.registrar(request);
    }

    @PostMapping("/login")
    @Operation(
            summary = "Inicia sesión y entrega un JWT",
            description = "Valida correo y contraseña contra la base de datos y retorna el token Bearer junto con los datos y rol autorizado del usuario."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Autenticación exitosa; retorna token JWT y datos del usuario"),
            @ApiResponse(responseCode = "400", description = "Solicitud mal formada o campos obligatorios vacíos", content = @Content),
            @ApiResponse(responseCode = "401", description = "Credenciales inválidas (correo o contraseña incorrectos)", content = @Content)
    })
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Datos del usuario autenticado",
            description = "Retorna el perfil y el rol vigente del usuario asociado al token Bearer JWT enviado en el encabezado Authorization."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Perfil del usuario autenticado"),
            @ApiResponse(responseCode = "401", description = "Token ausente, inválido o vencido", content = @Content),
            @ApiResponse(responseCode = "404", description = "Usuario asociado al token no encontrado", content = @Content)
    })
    public UsuarioResponse me(Authentication authentication) {
        return authService.perfil(Long.valueOf(authentication.getName()));
    }
}