package back.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.util.matcher.NegatedServerWebExchangeMatcher;
import org.springframework.security.web.server.util.matcher.OrServerWebExchangeMatcher;
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatchers;
import reactor.core.publisher.Mono;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;

@Configuration
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
public class SecurityConfig {

    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);

    @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri}")
    private String jwkSetUri;

    @Bean
    public ReactiveJwtDecoder jwtDecoder() {
        return NimbusReactiveJwtDecoder
                .withJwkSetUri(jwkSetUri)
                .jwsAlgorithm(SignatureAlgorithm.RS256)
                .build();
    }

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .securityMatcher(new NegatedServerWebExchangeMatcher(
                        new OrServerWebExchangeMatcher(
                                ServerWebExchangeMatchers.pathMatchers("/auth/login", "/auth/logout"),
                                ServerWebExchangeMatchers.pathMatchers(HttpMethod.GET, "/actuator/health")
                        )
                ))
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers(HttpMethod.POST, "/auth/register").hasRole("ADMIN")
                        .pathMatchers("/auth/users/*/roles/*").hasRole("ADMIN")
                        .anyExchange().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(grantedAuthoritiesExtractor()))
                )
                .build();
    }

    @Bean
    public Converter<Jwt, Mono<AbstractAuthenticationToken>> grantedAuthoritiesExtractor() {
        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(jwt -> {
            log.info("🔍 Procesando JWT. Subject: {}", jwt.getSubject());
            log.info("🔍 Claims completos: {}", jwt.getClaims());

            Collection<GrantedAuthority> authorities = new ArrayList<>();

            // Extraer roles de realm_access
            Map<String, Object> realmAccess = jwt.getClaim("realm_access");
            log.info("🔍 realm_access: {}", realmAccess);

            if (realmAccess != null) {
                Object rolesObj = realmAccess.get("roles");
                log.info("🔍 roles obj: {}", rolesObj);

                if (rolesObj instanceof Collection<?>) {
                    @SuppressWarnings("unchecked")
                    Collection<String> roles = (Collection<String>) rolesObj;
                    roles.stream()
                            .filter(role -> role != null && !role.isBlank())
                            .forEach(role -> {
                                authorities.add(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()));
                                log.info("✅ Rol agregado: ROLE_{}", role.toUpperCase());
                            });
                }
            }

            // Extraer roles de resource_access (del cliente específico)
            Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
            log.info("🔍 resource_access: {}", resourceAccess);

            if (resourceAccess != null) {
                @SuppressWarnings("unchecked")
                Map<String, Object> clientAccess = (Map<String, Object>) resourceAccess.get("tpi-backend-client");
                if (clientAccess != null) {
                    Object clientRolesObj = clientAccess.get("roles");
                    if (clientRolesObj instanceof Collection<?>) {
                        @SuppressWarnings("unchecked")
                        Collection<String> clientRoles = (Collection<String>) clientRolesObj;
                        clientRoles.stream()
                                .filter(role -> role != null && !role.isBlank())
                                .forEach(role -> {
                                    authorities.add(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()));
                                    log.info("✅ Rol de cliente agregado: ROLE_{}", role.toUpperCase());
                                });
                    }
                }
            }

            log.info("🔐 Authorities finales: {}", authorities);
            return authorities;
        });

        return new ReactiveJwtAuthenticationConverterAdapter(jwtAuthenticationConverter);
    }
}