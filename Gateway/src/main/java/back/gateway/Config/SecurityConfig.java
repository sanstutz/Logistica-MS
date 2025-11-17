package back.gateway.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchanges -> exchanges

                        .pathMatchers("/actuator/health", "/actuator/info").permitAll()

                        // Swagger
                        .pathMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()


                        .pathMatchers("/api/clientes/**/contenedores").hasAnyRole("ADMIN", "CLIENTE")
                        .pathMatchers("/api/clientes/**/solicitudes").hasAnyRole("ADMIN", "CLIENTE")
                        .pathMatchers("/api/solicitudes/**/seguimiento").hasAnyRole("ADMIN", "CLIENTE")


                                // Solicitudes / Clientes / Contenedores
                        .pathMatchers(
                                "/api/solicitudes/**",
                                "/api/clientes/**",
                                "/api/contenedores/**",
                                "/api/estados-solicitud/**",
                                "/api/estados-contenedor/**"
                        ).hasRole("ADMIN")

                        // Rutas / Tramos
                        .pathMatchers(
                                "/api/rutas/**",
                                "/api/tramos/**",
                                "/api/estados-ruta/**",
                                "/api/estados-tramo/**",
                                "/api/tipos-tramo/**"
                        ).hasRole("ADMIN")

                        // Camiones / Transportistas (rutas específicas primero)
                        .pathMatchers("/api/transportistas/**/camiones").hasAnyRole("ADMIN","TRANSPORTISTA")
                        .pathMatchers("/api/transportistas/**/tramos").hasAnyRole("ADMIN","TRANSPORTISTA")
                        .pathMatchers("/api/transportistas/**/tramos/**/inicio").hasAnyRole("ADMIN","TRANSPORTISTA")
                        .pathMatchers("/api/transportistas/**/tramos/**/fin").hasAnyRole("ADMIN","TRANSPORTISTA")

// Ahora sí, rutas generales SOLO ADMIN
                        .pathMatchers(
                                "/api/camiones/**",
                                "/api/transportistas/**",
                                "/api/estados-camion/**"
                        ).hasRole("ADMIN")

                        // Configuración / Tarifas
                        .pathMatchers(
                                "/api/configuracion-global/**",
                                "/api/tarifas-contenedor/**",
                                "/api/tarifas-camion/**",
                                "/api/tarifas-deposito/**",
                                "/api/calculos/**",
                                "/api/tipos-calculo/**"
                        ).hasRole("ADMIN")

                        // Auth libre
                        .pathMatchers("/auth/**").permitAll()

                        .anyExchange().permitAll()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(new KeycloakRoleConverter()))
                );

        return http.build();
    }
}
