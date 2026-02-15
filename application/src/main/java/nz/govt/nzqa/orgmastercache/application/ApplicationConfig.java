package nz.govt.nzqa.orgmastercache.application;

import nz.govt.nzqa.orgmastercache.core.PingService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {

    @Bean
    public PingService pingService(
            @Value("${redis.host:${REDIS_HOST:localhost}}") String redisHost,
            @Value("${redis.port:${REDIS_PORT:6379}}") int redisPort) {
        return new PingService(redisHost, redisPort);
    }
}
