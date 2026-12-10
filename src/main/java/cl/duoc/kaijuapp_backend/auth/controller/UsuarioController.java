package cl.duoc.kaijuapp_backend.auth.controller;

import cl.duoc.kaijuapp_backend.auth.dto.UsuarioCreateRequest;
import cl.duoc.kaijuapp_backend.auth.dto.UsuarioResponse;
import cl.duoc.kaijuapp_backend.auth.dto.UsuarioUpdateRequest;
import cl.duoc.kaijuapp_backend.auth.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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

import java.util.List;

@RestController
@RequestMapping("/v1/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "CRUD administrativo de usuarios y asignación de roles (requiere JWT con rol Administrador)")
@SecurityRequirement(name = "bearerAuth")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    @Operation(
            summary = "Lista todos los usuarios registrados",
            description = "Retorna el listado completo de usuarios con su rol asignado. Requiere rol Administrador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de usuarios"),
            @ApiResponse(responseCode = "401", description = "Token ausente, inválido o vencido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol insuficiente (requiere Administrador)", content = @Content)
    })
    public List<UsuarioResponse> listarUsuarios() {
        return usuarioService.listarUsuarios();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Consulta un usuario por su ID",
            description = "Obtiene el detalle de un usuario específico mediante su identificador numérico. Requiere rol Administrador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @ApiResponse(responseCode = "401", description = "Token ausente, inválido o vencido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol insuficiente (requiere Administrador)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
    })
    public UsuarioResponse obtenerUsuario(
            @Parameter(description = "ID numérico del usuario", example = "1")
            @PathVariable Long id) {
        return usuarioService.obtenerUsuarioPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Crea un usuario asignando su rol",
            description = "Registra un usuario desde administración indicando nombre, apellido, correo, contraseña y rol. Requiere rol Administrador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o rol inexistente", content = @Content),
            @ApiResponse(responseCode = "401", description = "Token ausente, inválido o vencido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol insuficiente (requiere Administrador)", content = @Content),
            @ApiResponse(responseCode = "409", description = "Correo ya registrado", content = @Content)
    })
    public UsuarioResponse crearUsuario(@Valid @RequestBody UsuarioCreateRequest request) {
        return usuarioService.crearUsuario(request);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Modifica datos y/o rol de un usuario",
            description = "Actualiza nombre, apellido, teléfono y rol de un usuario existente. El cambio de rol aplica en su siguiente inicio de sesión. Requiere rol Administrador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o rol inexistente", content = @Content),
            @ApiResponse(responseCode = "401", description = "Token ausente, inválido o vencido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol insuficiente (requiere Administrador)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
    })
    public UsuarioResponse modificarUsuario(
            @Parameter(description = "ID numérico del usuario a modificar", example = "2")
            @PathVariable Long id,
            @Valid @RequestBody UsuarioUpdateRequest request) {
        return usuarioService.modificarUsuario(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Elimina un usuario por su ID",
            description = "Elimina una cuenta existente. Impide que el administrador autenticado elimine su propia cuenta activa (409). Requiere rol Administrador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Usuario eliminado", content = @Content),
            @ApiResponse(responseCode = "401", description = "Token ausente, inválido o vencido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol insuficiente (requiere Administrador)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content),
            @ApiResponse(responseCode = "409", description = "No puede eliminar su propia cuenta activa", content = @Content)
    })
    public void eliminarUsuario(
            @Parameter(description = "ID numérico del usuario a eliminar", example = "2")
            @PathVariable Long id,
            Authentication authentication) {
        Long idActual = Long.valueOf(authentication.getName());
        usuarioService.eliminarUsuario(id, idActual);
    }
}