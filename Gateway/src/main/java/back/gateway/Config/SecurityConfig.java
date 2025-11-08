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

                        .pathMatchers("/actuator/health", "/actuator/info", "/swagger-ui.html").permitAll()


                        .pathMatchers(
                                "/api/solicitudes/**",
                                "/api/clientes/**",
                                "/api/contenedores/**",
                                "/api/estados-solicitud/**",
                                "/api/estados-contenedor/**"
                        ).hasAnyRole("ADMIN", "CLIENTE")


                        .pathMatchers(
                                "/api/rutas/**",
                                "/api/tramos/**",
                                "/api/estados-ruta/**",
                                "/api/estados-tramo/**",
                                "/api/tipos-tramo/**"
                        ).hasAnyRole("ADMIN", "TRANSPORTISTA")


                        .pathMatchers(
                                "/api/camiones/**",
                                "/api/transportistas/**",
                                "/api/estados-camion/**"
                        ).hasAnyRole("ADMIN", "TRANSPORTISTA")


                        .pathMatchers(
                                "/api/ciudades/**",
                                "/api/depositos/**",
                                "/api/contenedores-en-deposito/**",
                                "/api/estados-contenedor-deposito/**"
                        ).hasAnyRole("ADMIN", "TRANSPORTISTA")


                        .pathMatchers(
                                "/api/configuracion-global/**",
                                "/api/tarifas-contenedor/**",
                                "/api/tarifas-camion/**",
                                "/api/tarifas-deposito/**",
                                "/api/calculos/**",
                                "/api/tipos-calculo/**"
                        ).hasRole("ADMIN")

                        // Auth-service (solo admin puede gestionar usuarios)
                        .pathMatchers("/api/auth/**").permitAll()

                        .anyExchange().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));

        return http.build();
    }
}
