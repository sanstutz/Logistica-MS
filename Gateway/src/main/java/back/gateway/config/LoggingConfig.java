package back.gateway.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import reactor.core.publisher.Mono;

@Configuration
public class LoggingConfig {

    private static final Logger log = LoggerFactory.getLogger(LoggingConfig.class);

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    public GlobalFilter logginGlobalPreFilter() {
        return (exchange, chain) -> {
            log.info("🔵 Request: {} {} from {}",
                    exchange.getRequest().getMethod(),
                    exchange.getRequest().getPath(),
                    exchange.getRequest().getRemoteAddress()
            );
            return chain.filter(exchange).then(Mono.fromRunnable(() -> {
                log.info("🟢 Response: {} with status {}",
                        exchange.getRequest().getPath(),
                        exchange.getResponse().getStatusCode()
                );
            }));
        };
    }
}

