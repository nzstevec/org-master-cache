package nz.govt.nzqa.orgmastercache.application;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "AZURE_ISSUER_URI=https://example.invalid",
        "AZURE_APP_ID_URI=api://example-app-id"
})
class OrgMasterCacheApplicationTest {

    @Test
    void contextLoads() {
    }
}
