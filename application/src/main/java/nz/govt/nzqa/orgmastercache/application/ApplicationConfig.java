package nz.govt.nzqa.orgmastercache.application;

import nz.govt.nzqa.orgmastercache.core.PingService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {

    @Bean
    public PingService pingService() {
        return () -> "org-master-cache is running";
    }
}
