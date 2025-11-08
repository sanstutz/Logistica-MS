package back.solicitudes.Config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Solicitudes")
                        .version("1.0")
                        .description("API para gestión de solicitudes de contenedores")
                        .contact(new Contact()
                                .name("Equipo de Desarrollo")
                                .email("dev@example.com")));
    }
}

