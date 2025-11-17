package back.solicitudes.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
//                        .requestMatchers(
//                                "/v3/api-docs/**",
//                                "/swagger-ui/**",
//                                "/swagger-ui.html",
//                                "/swagger-resources/**",
//                                "/webjars/**"
//                        ).permitAll()
//                        .requestMatchers(
//                                "/api/solicitudes/**",
//                                "/api/clientes/**",
//                                "/api/contenedores/**",
//                                "/api/estados-solicitud/**",
//                                "/api/estados-contenedor/**"
//                        ).hasAnyRole("ADMIN")
//                        .requestMatchers(
//                                "/api/clientes/{id}/contenedores",
//                                "/api/clientes/{id}/solicitudes",
//                                "/api/solicitudes/{id}/seguimiento"
//                        ).hasAnyRole("ADMIN", "CLIENTE")
                        .anyRequest().permitAll()
                );
//                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));

        return http.build();
    }
}
