package back.rutas.Config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {
    @Bean
    public RestClient restClientMaps(@Value("${google.maps.url}") String mapsUrl) {
        return RestClient.builder()
                .baseUrl(mapsUrl)
                .build();
    }

    @Bean
    public RestClient restClientDepositos(@Value("${depositos.url}") String depositosUrl) {
        return RestClient.builder()
                .baseUrl(depositosUrl)
                .build();
    }

    @Bean
    public RestClient restClientTarifas(@Value("${tarifas.url}") String tarifasUrl) {
        return RestClient.builder()
                .baseUrl(tarifasUrl)
                .build();
    }

    @Bean
    public RestClient restClientCamiones(@Value("${camiones.url}") String camionesUrl) {
        return RestClient.builder()
                .baseUrl(camionesUrl)
                .build();
    }

    @Bean
    public RestClient restClientSolicitudes(@Value("${solicitudes.url}") String solicitudesUrl) {
        return RestClient.builder()
                .baseUrl(solicitudesUrl)
                .build();
    }
}