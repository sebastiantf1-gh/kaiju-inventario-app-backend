package cl.duoc.kaijuapp_backend.auth.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

// Agrega el botón "Authorize" en Swagger UI para pegar el JWT.
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Kaiju App API",
                version = "v1",
                description = "API REST de autenticación JWT y gestión de usuarios para la aplicación móvil Kaiju. "
                        + "Los roles y permisos (Administrador, Encargado de inventario y Vendedor) son validados en el servidor."
        )
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Token JWT obtenido desde POST /api/v1/auth/login. Pegar solo el token sin el prefijo 'Bearer '."
)
public class OpenApiConfig {
}