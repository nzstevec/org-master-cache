package nz.govt.nzqa.orgmastercache.application;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OrgMasterCacheApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrgMasterCacheApplication.class, args);
    }
}
