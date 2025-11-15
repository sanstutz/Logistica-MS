package back.depositos.msdepositos.Config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {
    @Bean
    public RestClient restClientTarifas(@Value("${tarifas.url}") String tarifasUrl) {
        return RestClient.builder()
                .baseUrl(tarifasUrl)
                .build();
    }
}