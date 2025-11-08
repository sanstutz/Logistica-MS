package back.gateway.Config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GWConfig {
    @Bean
    public RouteLocator configurarRutas(RouteLocatorBuilder builder) {
        return builder.routes()


                .route("solicitudes-service", r -> r
                        .path(
                                "/api/solicitudes/**",
                                "/api/clientes/**",
                                "/api/contenedores/**",
                                "/api/estados-solicitud/**",
                                "/api/estados-contenedor/**"
                        )
                        .uri("http://solicitudes-service:8081") // nombre del contenedor en Docker
                )


                .route("rutas-service", r -> r
                        .path(
                                "/api/rutas/**",
                                "/api/tramos/**",
                                "/api/estados-ruta/**",
                                "/api/estados-tramo/**",
                                "/api/tipos-tramo/**"
                        )
                        .uri("http://rutas-service:8082")
                )

                .route("flota-service", r -> r
                        .path(
                                "/api/camiones/**",
                                "/api/transportistas/**",
                                "/api/estados-camion/**"
                        )
                        .uri("http://flota-service:8083")
                )

                .route("depositos-service", r -> r
                        .path(
                                "/api/ciudades/**",
                                "/api/depositos/**",
                                "/api/contenedores-en-deposito/**",
                                "/api/estados-contenedor-deposito/**"
                        )
                        .uri("http://depositos-service:8084")
                )

                .route("tarifas-service", r -> r
                        .path(
                                "/api/configuracion-global/**",
                                "/api/tarifas-contenedor/**",
                                "/api/tarifas-camion/**",
                                "/api/tarifas-deposito/**",
                                "/api/calculos/**",
                                "/api/tipos-calculo/**"
                        )
                        .uri("http://tarifas-service:8085")
                )

                .route("auth-service", r-> r
                        .path("/api/auth/**")
                        .uri("http://auth-service:8087")
                )


                .route("default", r -> r
                        .path("/api/health", "/")
                        .filters(f -> f.setPath("/api/health"))
                        .uri("http://solicitudes-service:8081")
                )

                .build();
    }
}
